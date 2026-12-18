package nextstep.member.domain;

import org.springframework.data.repository.Repository;

import java.util.Optional;

/** 회원 저장소. 필요한 메서드만 선언하고 구현은 Spring Data JPA가 만든다. */
public interface MemberRepository extends Repository<Member, Long> {

    Optional<Member> findById(Long id);

    Member save(Member member);
}
