package nextstep.member.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointTest {

    @Test
    void 포인트를_더하면_합한_포인트가_된다() {
        assertThat(new Point(300).plus(new Point(200))).isEqualTo(new Point(500));
    }

    @Test
    void 포인트를_빼면_남은_포인트가_된다() {
        assertThat(new Point(500).minus(new Point(200))).isEqualTo(new Point(300));
    }
}