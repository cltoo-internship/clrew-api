-- 2026-11-16 베타 테스트 데이터 (운영 요청 1·2·4번). 8주차 인증 규칙(3번)은 코드 변경이라 여기 없다.
--   1. 기존 인증카드 전부 삭제 → D-1 ~ D-14 대회 9개에 인증카드 2장씩
--   2. '2027 러닝 트렌드 세미나 with 클투'(race 102) soft delete
--   4. 기존 게시글·댓글 전부 삭제 → 같은 9개 대회에 [test] 게시글 16개 + 샘플 댓글 8개
--
-- 실행 (한 트랜잭션, 중간 실패 시 전부 롤백):
--   psql -h 127.0.0.1 -p 15432 -U clrew -d clrew -v ON_ERROR_STOP=1 --single-transaction -f scripts/testdata/2026-11-16-beta-test-data.sql
-- 전제: 기준일 2026-11-16. 대상 대회 id 는 그날 DB 기준으로 박아 둔 값이라 다른 날 돌리면 아래 가드에서 멈춘다.

-- 인증카드·게시글 작성자. 인증은 회원당 하루 1번 규칙이 있어 이 두 회원은 11/15·11/16 에 앱에서 인증할 수 없게 된다.
\set member_a 4
\set member_b 5

-- ───────────────────────── 가드: 대상 대회 9개가 모두 활성인지
do $$
declare n int;
begin
  select count(*) into n from race
  where id in (178, 173, 72, 174, 175, 176, 60, 79, 177) and deleted_at is null;
  if n <> 9 then
    raise exception '대상 대회가 9개가 아닙니다 (%개). 대회 id 를 다시 확인하세요.', n;
  end if;
end $$;

-- ───────────────────────── 1. 기존 인증카드 전부 삭제
-- 사진 카드가 참조한 media 는 soft delete (S3 객체는 남는다)
update media set deleted_at = now()
where deleted_at is null and id in (select media_id from certification where media_id is not null);
delete from certification_reaction;
delete from certification_race;
delete from certification;

-- ───────────────────────── 2. 세미나 soft delete
-- cltoo 재조회(upsertRace)는 (source, source_id) 로 찾아 덮어쓰기만 하고 deleted_at 은 건드리지 않아 다시 살아나지 않는다.
update race set deleted_at = now() where id = 102 and deleted_at is null;

-- ───────────────────────── 1. 인증카드 2장씩
-- 주차 범위: 11/20·11/21 대회는 8주차(D-6~D-0), 11/28 대회는 7주차(11/15~11/21), 11/29 대회는 7주차(11/16~11/22).
-- 그래서 11/15 카드는 11/29 대회를 뺀 6개에, 11/16 카드는 11/29 대회 3개에 붙여 대회마다 정확히 2장이 된다.
-- 회원당 하루 1번 규칙(certificationRaceRepository.findMyCertificationIdOn) 때문에 같은 날 같은 회원 카드는 1장만 둔다.
insert into certification (member_id, run_date, distance_m, duration_sec, media_id, card_template, card_color_index, card_record, card_stickers, created_at, updated_at)
values (:member_a, date '2026-11-15', 5200, 1900, null, 'BASIC', 0, null, '[]'::jsonb, timestamp '2026-11-15 07:40:00', timestamp '2026-11-15 07:40:00')
returning id as cert_a1 \gset
insert into certification (member_id, run_date, distance_m, duration_sec, media_id, card_template, card_color_index, card_record, card_stickers, created_at, updated_at)
values (:member_b, date '2026-11-15', 8000, 2892, null, 'CHARACTER_1', 1, null, '[]'::jsonb, timestamp '2026-11-15 19:05:00', timestamp '2026-11-15 19:05:00')
returning id as cert_b1 \gset
insert into certification (member_id, run_date, distance_m, duration_sec, media_id, card_template, card_color_index, card_record, card_stickers, created_at, updated_at)
values (:member_a, date '2026-11-16', 3100, 1170, null, 'CHARACTER_COLOR', 3, null, '[]'::jsonb, timestamp '2026-11-16 06:50:00', timestamp '2026-11-16 06:50:00')
returning id as cert_a2 \gset
insert into certification (member_id, run_date, distance_m, duration_sec, media_id, card_template, card_color_index, card_record, card_stickers, created_at, updated_at)
values (:member_b, date '2026-11-16', 10000, 3500, null, 'CHARACTER_2', 0, null, '[]'::jsonb, timestamp '2026-11-16 08:15:00', timestamp '2026-11-16 08:15:00')
returning id as cert_b2 \gset

-- week_number 는 ChallengeSchedule.findWeekNumber 와 같은 식: 8 - (대회일 - 인증일) / 7
create temp table seed_cert (certification_id bigint, member_id bigint, run_date date, race_id bigint) on commit drop;
insert into seed_cert
select :cert_a1, :member_a, date '2026-11-15', r from unnest(array[178, 173, 72, 174, 175, 176]) r
union all select :cert_b1, :member_b, date '2026-11-15', r from unnest(array[178, 173, 72, 174, 175, 176]) r
union all select :cert_a2, :member_a, date '2026-11-16', r from unnest(array[60, 79, 177]) r
union all select :cert_b2, :member_b, date '2026-11-16', r from unnest(array[60, 79, 177]) r;

insert into certification_race (certification_id, race_id, member_id, week_number, run_date, created_at, updated_at)
select s.certification_id, s.race_id, s.member_id,
       8 - (r.start_at::date - s.run_date) / 7,
       s.run_date, c.created_at, c.created_at
from seed_cert s
join race r on r.id = s.race_id
join certification c on c.id = s.certification_id;

-- 앱에서 인증하면 관심 대회로도 등록된다 (raceBookmarkBo.bookmarkRacesForMember)
insert into race_bookmark (member_id, race_id, created_at, updated_at)
select distinct member_id, race_id, now(), now() from seed_cert
on conflict (member_id, race_id) do nothing;

-- ───────────────────────── 4. 기존 게시글·댓글 전부 삭제
delete from community_comment;
delete from community_post_image;
delete from community_post;

-- ───────────────────────── 4. [test] 게시글
create temp table seed_tpl (tpl int, category text, title text, content text) on commit drop;
insert into seed_tpl values
  (1, '대회 정보', '[test] 코스 난이도 어느 정도일까요?',
      E'이번에 처음 열리는 대회라 코스 정보가 많지 않네요. 고저도 보신 분 계신가요? 오르막이 많은 코스인지 궁금해요!'),
  (2, '준비·교통', '[test] 대회 당일 다들 어떻게 이동하시나요?',
      E'대회 당일 사람이 많이 몰릴 것 같은데 자차보다는 대중교통이 나을까요? 다들 어떻게 이동하실 예정인지 궁금해요.'),
  (3, '잡담', '[test] 이번 대회 참가하시는 분들 계신가요?',
      E'첫 개최라 그런지 정보가 많지 않네요! 이번 대회 참가하시는 분들 목표 거리랑 기록 궁금해요. 저는 일단 무사 완주가 목표입니다 ㅎㅎ');

-- 대회별로 1~3개 조합. seq 는 작성 시각 간격용
create temp table seed_post (seq int, race_id bigint, tpl int, author bigint, post_id bigint) on commit drop;
insert into seed_post (seq, race_id, tpl, author) values
  ( 1, 178, 1, :member_a), ( 2, 178, 2, :member_b), ( 3, 178, 3, :member_a),   -- 1박2일 한옥 런트립 in 수원 (11/20)
  ( 4, 173, 1, :member_b),                                                     -- 평택 부락산둘레길 햄버거 브런치런 (11/21)
  ( 5,  72, 2, :member_a), ( 6,  72, 3, :member_b),                            -- AMAZING THAILAND MARATHON BANGKOK (11/28)
  ( 7, 174, 1, :member_b), ( 8, 174, 2, :member_a),                            -- 화성 봉담 알프스 16k 트레일런 (11/28)
  ( 9, 175, 3, :member_a),                                                     -- 이천 런린이에서 마라토너까지 (11/28)
  (10, 176, 1, :member_b), (11, 176, 3, :member_a),                            -- 광명 아브뉴프랑 치킨런 (11/28)
  (12,  60, 2, :member_b),                                                     -- Firenze Marathon (11/29)
  (13,  79, 1, :member_a), (14,  79, 2, :member_b), (15,  79, 3, :member_a),   -- UW Medicine Seattle Marathon (11/29)
  (16, 177, 1, :member_b);                                                     -- 부천중앙공원 RUN & RESET (11/29)

insert into community_post (community_id, member_id, community_post_category_id, title, content, view_count, created_at, updated_at)
select c.id, sp.author, cat.id, t.title, t.content, 0,
       timestamp '2026-11-14 09:00:00' + sp.seq * interval '3 hours 17 minutes',
       timestamp '2026-11-14 09:00:00' + sp.seq * interval '3 hours 17 minutes'
from seed_post sp
join seed_tpl t on t.tpl = sp.tpl
join community c on c.race_id = sp.race_id and c.deleted_at is null
join community_post_category cat on cat.community_id = c.id and cat.name = t.category and cat.deleted_at is null;

-- 방금 넣은 글 id 를 (대회, 템플릿) 으로 되찾는다. 한 대회에 같은 템플릿은 한 번만 쓴다
update seed_post sp set post_id = p.id
from community_post p
join community c on c.id = p.community_id
join seed_tpl t on t.title = p.title
where c.race_id = sp.race_id and t.tpl = sp.tpl;

-- 글쓴이는 커뮤니티 참여 회원으로도 넣는다 (앱에서는 글 쓰기 전에 참여한다)
insert into community_member (community_id, member_id, created_at, updated_at)
select distinct c.id, sp.author, now(), now()
from seed_post sp join community c on c.race_id = sp.race_id
on conflict (community_id, member_id) do nothing;

-- ───────────────────────── 4. 샘플 댓글 (일부 글에 1~2개)
create temp table seed_comment (race_id bigint, tpl int, member_id bigint, minutes_after int, content text) on commit drop;
insert into seed_comment values
  (178, 1, :member_b,  42, '작년 코스 지도 보니 중반에 완만한 오르막이 한 번 있었어요. 크게 힘든 구간은 아니었습니다!'),
  (178, 1, :member_a,  95, '감사합니다! 그럼 페이스 조절만 잘 하면 될 것 같네요 ㅎㅎ'),
  (178, 3, :member_b,  30, '저도 참가해요! 10K 목표는 55분인데 무사 완주가 먼저죠 ㅎㅎ'),
  ( 72, 2, :member_b,  61, '지하철 첫차 타고 갈 생각이에요. 주차장이 좁다고 들어서요.'),
  (174, 1, :member_a,  25, '트레일이라 오르막이 꽤 있을 거예요. 평지 러닝보다 시간 여유 두세요!'),
  (176, 3, :member_b,  50, '저는 5K 신청했어요. 끝나고 치킨 먹는 게 진짜 목표입니다 ㅎㅎ'),
  ( 79, 2, :member_a,  33, '행사장 근처 주차가 어렵다고 해서 저는 대중교통으로 가요.'),
  ( 79, 2, :member_b, 120, '저도요! 출발 시간이 일러서 전날 근처에서 자는 것도 고민 중이에요.');

insert into community_comment (community_post_id, member_id, content, created_at, updated_at)
select sp.post_id, sc.member_id, sc.content,
       p.created_at + sc.minutes_after * interval '1 minute',
       p.created_at + sc.minutes_after * interval '1 minute'
from seed_comment sc
join seed_post sp on sp.race_id = sc.race_id and sp.tpl = sc.tpl
join community_post p on p.id = sp.post_id;

-- ───────────────────────── 결과 확인
select '인증카드' as what, count(*) from certification
union all select '대회별 인증 연결', count(*) from certification_race
union all select '게시글', count(*) from community_post where deleted_at is null
union all select '댓글', count(*) from community_comment where deleted_at is null
union all select '세미나 삭제됨', count(*) from race where id = 102 and deleted_at is not null;

select r.id, r.name, r.start_at::date,
       (select count(*) from certification_race cr where cr.race_id = r.id) as cards,
       (select string_agg(distinct cr.week_number::text, ',') from certification_race cr where cr.race_id = r.id) as week,
       (select count(*) from community_post p join community c on c.id = p.community_id where c.race_id = r.id) as posts,
       (select count(*) from community_comment cm join community_post p on p.id = cm.community_post_id join community c on c.id = p.community_id where c.race_id = r.id) as comments
from race r
where r.id in (178, 173, 72, 174, 175, 176, 60, 79, 177)
order by r.start_at, r.id;
