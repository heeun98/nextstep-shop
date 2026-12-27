-- 포인트 적립과 사용: 회원의 보유 포인트. 가입 직후(기존 행 포함) 0이다.
ALTER TABLE member
    ADD COLUMN points INTEGER NOT NULL DEFAULT 0;