package nextstep.member.domain;

import nextstep.common.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    @Test
    void 가입한_회원의_이름은_입력한_이름이다() {
        Member member = Member.join("철수");

        assertThat(member.getName()).isEqualTo("철수");
    }

    @Test
    void 가입한_회원의_등급은_일반이다() {
        Member member = Member.join("철수");

        assertThat(member.getGrade()).isEqualTo(Grade.NORMAL);
    }

    @Test
    void 가입한_회원의_보유_포인트는_0이다() {
        Member member = Member.join("철수");

        assertThat(member.points()).isEqualTo(Point.zero());
    }

    @Test
    void 포인트를_적립하면_보유_포인트가_늘어난다() {
        Member member = Member.join("철수");

        member.earn(new Point(300));

        assertThat(member.points()).isEqualTo(new Point(300));
    }

    @Test
    void 포인트를_사용하면_보유_포인트가_줄어든다() {
        Member member = Member.join("철수");
        member.earn(new Point(500));

        member.use(new Point(200));

        assertThat(member.points()).isEqualTo(new Point(300));
    }

    @Test
    void 보유_포인트보다_많이_사용할_수_없다() {
        Member member = Member.join("철수");
        member.earn(new Point(2_000));

        assertThatThrownBy(() -> member.use(new Point(3_000)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("보유 포인트보다 많이 사용할 수 없습니다.");
        assertThat(member.points()).isEqualTo(new Point(2_000));
    }

    @Test
    void 등급을_바꾸면_바꾼_등급이_된다() {
        Member member = Member.join("철수");

        member.changeGrade(Grade.VIP);

        assertThat(member.getGrade()).isEqualTo(Grade.VIP);
    }
}
