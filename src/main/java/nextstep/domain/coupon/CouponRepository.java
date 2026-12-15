package nextstep.domain.coupon;

/** 쿠폰 저장소 포트. 구현은 infrastructure가 담당한다. */
public interface CouponRepository {

    /** 없으면 null을 돌려준다. */
    Coupon findByCode(String code);

    Coupon save(Coupon coupon);
}
