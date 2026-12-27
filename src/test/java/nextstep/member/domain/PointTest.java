package nextstep.member.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointTest {

    @Test
    void 포인트를_더하면_합한_포인트가_된다() {
        assertThat(Point.of(300).plus(Point.of(200))).isEqualTo(Point.of(500));
    }

    @Test
    void 포인트를_빼면_남은_포인트가_된다() {
        assertThat(Point.of(500).minus(Point.of(200))).isEqualTo(Point.of(300));
    }
}