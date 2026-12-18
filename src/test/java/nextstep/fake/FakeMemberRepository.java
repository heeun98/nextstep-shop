package nextstep.fake;

import nextstep.member.domain.Member;
import nextstep.member.domain.MemberRepository;

import java.util.Optional;

public class FakeMemberRepository extends FakeRepository<Member> implements MemberRepository {

    @Override
    public Optional<Member> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Member save(Member member) {
        return saveWithId(member);
    }
}
