package nextstep.order.domain;

import nextstep.member.domain.Point;

import java.util.Objects;

/**
 * 원화 금액 값 객체. 요구사항의 두 원칙을 타입으로 보장한다 —
 * 어떤 단계에서도 금액은 0원 미만으로 내려가지 않고(생성 시 거부, 하한 차감),
 * 퍼센트 계산의 원 단위 미만은 버린다.
 */
public class Money {

    public static final Money ZERO = new Money(0);

    private final int value;

    public Money(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("금액은 0원 미만이 될 수 없습니다: " + value);
        }
        this.value = value;
    }

    public Money plus(Money other) {
        return new Money(value + other.value);
    }

    /** 할인(차감)한다. 할인은 이 금액까지만 적용된다 — 0원 미만으로 내려가지 않는다. */
    public Money discount(Money other) {
        return new Money(Math.max(0, value - other.value));
    }

    /** 포인트로 낸 만큼 할인(차감)한다. 1포인트는 1원이다. */
    public Money discount(Point points) {
        return discount(new Money(points.value()));
    }

    /** 이 금액만큼의 포인트. 1포인트는 1원이다. */
    public Point toPoint() {
        return new Point(value);
    }

    /** 이 금액의 percent%. 원 단위 미만은 버린다. */
    public Money percent(int percent) {
        return new Money(value * percent / 100);
    }

    public Money min(Money other) {
        return new Money(Math.min(value, other.value));
    }

    public boolean isAtLeast(Money other) {
        return value >= other.value;
    }

    /** 표현 계층이나 외부 포트에 값을 전달하기 위한 최소한의 접근자. */
    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Money)) {
            return false;
        }
        return value == ((Money) other).value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value + "원";
    }
}