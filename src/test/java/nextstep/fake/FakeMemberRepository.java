package nextstep.fake;

import nextstep.domain.member.Member;
import nextstep.infrastructure.member.MemberRepository;

public class FakeMemberRepository extends FakeJpaRepository<Member> implements MemberRepository {
}
