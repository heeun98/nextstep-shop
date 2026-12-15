package nextstep.domain.member;

import lombok.RequiredArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
import org.springframework.stereotype.Component;

/** 회원 조회 구현체. 부재 처리 규칙(없으면 예외)을 한곳에 소유한다. */
@Component
@RequiredArgsConstructor
public class MemberReader {

    private final MemberRepository memberRepository;

    public Member read(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("존재하지 않는 회원입니다: " + id));
    }
}
