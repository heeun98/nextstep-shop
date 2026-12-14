package nextstep.domain.member;

import lombok.RequiredArgsConstructor;
import nextstep.domain.member.Grade;
import nextstep.domain.member.Member;
import nextstep.infrastructure.member.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public Long join(String name) {
        return memberRepository.save(Member.join(name)).getId();
    }

    @Transactional
    public void changeGrade(Long id, Grade grade) {
        find(id).changeGrade(grade);
    }

    public Member find(Long id) {
        return memberRepository.findById(id).orElseThrow();
    }
}
