package nextstep.infrastructure.member;

import lombok.RequiredArgsConstructor;
import nextstep.domain.member.Member;
import nextstep.domain.member.MemberRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** MemberRepository 포트의 JPA 구현. 도메인 모델과 영속성 모델을 오가며 변환한다. */
@Repository
@RequiredArgsConstructor
public class MemberRepositoryAdapter implements MemberRepository {

    private final MemberJpaRepository memberJpaRepository;

    @Override
    public Optional<Member> findById(Long id) {
        return memberJpaRepository.findById(id).map(MemberEntity::toDomain);
    }

    @Override
    public Member save(Member member) {
        return memberJpaRepository.save(MemberEntity.from(member)).toDomain();
    }
}
