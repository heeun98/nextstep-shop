package nextstep.member;

import lombok.RequiredArgsConstructor;
import nextstep.member.Grade;
import nextstep.member.Member;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberReader memberReader;

    @Transactional
    public Long join(String name) {
        return memberRepository.save(Member.join(name)).getId();
    }

    @Transactional
    public void changeGrade(Long id, Grade grade) {
        Member member = find(id);
        member.changeGrade(grade);
        memberRepository.save(member);
    }

    public Member find(Long id) {
        return memberReader.read(id);
    }
}
