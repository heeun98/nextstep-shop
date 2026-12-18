package nextstep.fake;

import nextstep.member.Member;
import nextstep.member.MemberRepository;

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
