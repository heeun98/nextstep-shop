-- 할인 한도 정률 쿠폰: 할인 한도(원). NULL이면 한도 없음 — 기존 쿠폰과 같다.
-- 컬럼명은 limit가 SQL 예약어라 discount_limit로 한다.
ALTER TABLE coupon
    ADD COLUMN discount_limit INTEGER;
