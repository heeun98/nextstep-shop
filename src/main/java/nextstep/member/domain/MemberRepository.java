package nextstep.member.domain;

import java.util.Optional;

/** 도메인이 소유한 회원 저장소 포트. 구현은 infra의 Spring Data JPA 어댑터가 제공한다. */
public interface MemberRepository {

    Optional<Member> findById(Long id);

    Member save(Member member);
}
