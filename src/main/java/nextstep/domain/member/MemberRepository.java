package nextstep.domain.member;

import java.util.Optional;

/** 회원 저장소 포트. 구현은 infrastructure가 담당한다. */
public interface MemberRepository {

    Optional<Member> findById(Long id);

    Member save(Member member);
}
