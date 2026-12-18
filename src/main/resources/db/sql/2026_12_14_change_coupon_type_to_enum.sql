-- 쿠폰 종류를 숫자 코드 대신 CouponType enum 이름으로 저장한다.
ALTER TABLE coupon
    ALTER COLUMN type TYPE VARCHAR(20)
        USING CASE type
                  WHEN 1 THEN 'FIXED_AMOUNT'
                  WHEN 2 THEN 'FIXED_RATE'
                  WHEN 3 THEN 'FREE_SHIPPING'
            END;