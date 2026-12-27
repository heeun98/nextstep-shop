package nextstep.member.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.domain.MemberRepository;
import nextstep.member.domain.Point;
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
        Member member = find(id);
        member.changeGrade(grade);  // 영속 상태라 변경감지로 저장된다
    }

    public Point points(Long id) {
        return find(id).points();
    }

    public Member find(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("존재하지 않는 회원입니다: " + id));
    }
}
