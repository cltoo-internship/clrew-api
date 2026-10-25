package com.mooncademy.application.util

import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager

/**
 * 현재 트랜잭션이 커밋된 뒤에 block 을 실행한다. 트랜잭션이 없으면 즉시 실행.
 * 외부 API 호출·메시지 발행처럼 "DB 가 롤백되면 실행되어선 안 되는" 부수효과는 이걸로 감싼다.
 * 주의: block 안에서는 영속성 컨텍스트가 이미 닫혀 있으므로 lazy 컬렉션에 접근하지 말고 필요한 값은 미리 꺼내 둔다.
 */
fun runAfterTransactionCommit(block: () -> Unit) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
        block()
        return
    }

    TransactionSynchronizationManager.registerSynchronization(
        object : TransactionSynchronization {
            override fun afterCommit() {
                block()
            }
        },
    )
}
