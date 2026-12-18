package nextstep.member.application;

import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.domain.MemberReader;
import nextstep.member.domain.MemberRepository;

import lombok.RequiredArgsConstructor;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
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
        member.changeGrade(grade);  // 영속 상태라 변경감지로 저장된다
    }

    public Member find(Long id) {
        return memberReader.read(id);
    }
}
