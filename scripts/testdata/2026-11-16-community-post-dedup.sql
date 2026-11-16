-- 2026-11-16 정보 나눠요 중복 [test] 글 정리. 2026-11-16-beta-test-data.sql 이 템플릿 3개를 16개 글로 돌려 써서 같은 제목·내용이 반복됐다.
--   1. 템플릿마다 1개만 남기고 나머지 13개 글 + 그 글의 댓글을 soft delete (앱 삭제와 같이 deleted_at 만 채운다)
--   2. 글이 없어진 대회 6곳에 서로 다른 [test] 글 7개 추가 → 정보 나눠요 글 10개가 모두 다른 내용
--
-- 남기는 글 (댓글이 대회 내용과 맞고, 앱에서 단 댓글이 붙은 쪽)
--   59 화성 봉담 알프스 16k 트레일런 · 대회 정보 · 코스 난이도 어느 정도일까요?
--   56 UW Medicine Seattle Marathon · 준비·교통 · 대회 당일 다들 어떻게 이동하시나요? (우니 댓글 43 포함)
--   61 이천 런린이에서 마라토너까지 · 잡담 · 이번 대회 참가하시는 분들 계신가요? (우니 댓글 42 포함)
-- 지우는 글: 52 53 54 55 57 58 60 62 63 64 65 66 67 (52 에 앱에서 단 러닝짱 댓글 41 도 같이 지워진다)
--
-- 실행 (한 트랜잭션, 중간 실패 시 전부 롤백):
--   psql -h 127.0.0.1 -p 15432 -U clrew -d clrew -v ON_ERROR_STOP=1 --single-transaction -f scripts/testdata/2026-11-16-community-post-dedup.sql
-- 전제: 2026-11-16 15시 기준 DB. 지울 글이 이미 지워졌거나 바뀌었으면 아래 가드에서 멈춘다.

-- 새 글 작성자. 2026-11-16-beta-test-data.sql 과 같은 회원
\set member_a 4
\set member_b 5

-- ───────────────────────── 가드: 지울 글 13개가 모두 활성 [test] 글인지, 남길 글 3개가 살아 있는지
do $$
declare
  n_delete int;
  n_keep int;
begin
  select count(*) into n_delete from community_post
  where id in (52, 53, 54, 55, 57, 58, 60, 62, 63, 64, 65, 66, 67)
    and deleted_at is null and title like '[test]%';
  select count(*) into n_keep from community_post
  where id in (56, 59, 61) and deleted_at is null;
  if n_delete <> 13 or n_keep <> 3 then
    raise exception '지울 글 %개(13 기대), 남길 글 %개(3 기대). 글 목록을 다시 확인하세요.', n_delete, n_keep;
  end if;
end $$;

-- ───────────────────────── 1. 중복 글 soft delete
-- 앱(communityPostService.deleteCommunityPost)은 글만 지우지만, 지운 글의 댓글이 댓글 수·내 활동에 남지 않게 같이 지운다
update community_comment set deleted_at = now(), updated_at = now()
where deleted_at is null
  and community_post_id in (52, 53, 54, 55, 57, 58, 60, 62, 63, 64, 65, 66, 67);

update community_post set deleted_at = now(), updated_at = now()
where deleted_at is null
  and id in (52, 53, 54, 55, 57, 58, 60, 62, 63, 64, 65, 66, 67);

-- ───────────────────────── 2. 서로 다른 [test] 글 7개
-- 작성 시각은 남긴 글(11/15 07:59, 11/15 14:33, 11/16 06:58) 사이사이에 끼워 피드 순서가 섞이게 한다
create temp table seed_new_post (race_id bigint, category text, author bigint, created_at timestamp, title text, content text) on commit drop;
insert into seed_new_post values
  (178, '준비·교통', :member_a, timestamp '2026-11-14 11:20:00',
      '[test] 한옥 숙소 짐은 어디에 맡기나요?',
      E'1박2일 일정이라 짐이 좀 있을 것 같은데, 달리는 동안 가방을 맡길 곳이 있는지 궁금해요. 체크인 전에 짐 맡겨 두신 분 계신가요?'),
  (173, '대회 정보', :member_b, timestamp '2026-11-14 20:45:00',
      '[test] 둘레길 코스, 로드화로도 괜찮을까요?',
      E'부락산 둘레길은 처음 가 봐요. 흙길이나 계단 구간이 많으면 트레일화를 신어야 할 것 같은데, 로드화로도 충분한지 아시는 분 계신가요?'),
  ( 72, '준비·교통', :member_a, timestamp '2026-11-15 09:10:00',
      '[test] 방콕 더위 대비 어떻게 하세요?',
      E'새벽 출발이어도 방콕은 습하고 덥다고 들었어요. 급수 말고 따로 챙기시는 염분 보충제나 쿨링 용품 있으면 공유해 주세요!'),
  (176, '대회 정보', :member_b, timestamp '2026-11-15 18:30:00',
      '[test] 완주하고 치킨은 현장에서 받나요?',
      E'치킨런이라 완주하면 치킨을 준다고 봤는데, 행사장에서 바로 받는 건지 교환권으로 나중에 쓰는 건지 헷갈려요. 아시는 분 알려 주세요!'),
  (178, '잡담', :member_b, timestamp '2026-11-15 22:05:00',
      '[test] 런트립 끝나고 수원 맛집 추천해 주세요',
      E'둘째 날 러닝 끝나고 행궁동 쪽에서 밥 먹고 올라가려고 해요. 다녀오신 분들 추천 부탁드려요. 러닝 후라 든든한 메뉴면 더 좋아요 ㅎㅎ'),
  ( 60, '잡담', :member_a, timestamp '2026-11-16 09:40:00',
      '[test] 피렌체 원정 가시는 분들 일정 공유해요',
      E'저는 대회 사흘 전에 들어가서 시차 적응하고, 끝나고 이틀 더 머물 예정이에요. 다들 며칠 일찍 들어가시는지, 일정 어떻게 잡으셨는지 궁금해요.'),
  (177, '후기', :member_b, timestamp '2026-11-16 12:15:00',
      '[test] 부천중앙공원 미리 한 바퀴 뛰어 본 후기',
      E'대회 전에 공원을 미리 한 바퀴 뛰어 봤어요. 아침에는 산책하시는 분들이 많아서 속도를 조금 줄였는데, 대회 당일엔 코스 통제가 되겠죠? 다들 당일에 뵈어요!');

insert into community_post (community_id, member_id, community_post_category_id, title, content, view_count, created_at, updated_at)
select c.id, s.author, cat.id, s.title, s.content, 0, s.created_at, s.created_at
from seed_new_post s
join community c on c.race_id = s.race_id and c.deleted_at is null
join community_post_category cat on cat.community_id = c.id and cat.name = s.category and cat.deleted_at is null;

-- 대회·말머리를 못 찾아 빠진 글이 있으면 멈춘다 (join 이라 조용히 빠질 수 있다)
do $$
declare n int;
begin
  select count(*) into n from community_post p
  join seed_new_post s on s.title = p.title
  where p.deleted_at is null;
  if n <> 7 then
    raise exception '새 글이 %개만 들어갔습니다 (7 기대). 대회 커뮤니티·말머리를 확인하세요.', n;
  end if;
end $$;

-- 글쓴이는 커뮤니티 참여 회원으로도 넣는다 (앱에서는 글 쓰기 전에 참여한다)
insert into community_member (community_id, member_id, created_at, updated_at)
select distinct c.id, s.author, now(), now()
from seed_new_post s join community c on c.race_id = s.race_id and c.deleted_at is null
on conflict (community_id, member_id) do nothing;

-- ───────────────────────── 결과 확인: 활성 글 수와 서로 다른 제목 수가 같아야 한다
select count(*) as posts, count(distinct title) as distinct_titles, count(distinct content) as distinct_contents
from community_post where deleted_at is null;

select p.id, r.name as race, cat.name as category, p.title, p.created_at,
       (select count(*) from community_comment cm where cm.community_post_id = p.id and cm.deleted_at is null) as comments
from community_post p
join community c on c.id = p.community_id
join race r on r.id = c.race_id
left join community_post_category cat on cat.id = p.community_post_category_id
where p.deleted_at is null
order by p.created_at desc;
