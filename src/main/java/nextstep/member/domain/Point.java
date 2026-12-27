package nextstep.member.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.util.Objects;

/** 회원이 보유한 포인트. 1포인트는 1원이다. */
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Point {

    @Column(name = "points", nullable = false)
    private int value;

    private Point(int value) {
        this.value = value;
    }

    public static Point zero() {
        return new Point(0);
    }

    public static Point of(int value) {
        return new Point(value);
    }

    public Point plus(Point other) {
        return new Point(value + other.value);
    }

    public Point minus(Point other) {
        return new Point(value - other.value);
    }

    public boolean isLessThan(Point other) {
        return value < other.value;
    }

    /** 표현 계층에 값을 전달하기 위한 최소한의 접근자. */
    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Point)) {
            return false;
        }
        return value == ((Point) other).value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}