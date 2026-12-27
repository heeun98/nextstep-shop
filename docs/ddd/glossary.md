# 유비쿼터스 언어 용어집 (인덱스)

**원본은 요구사항이다** — 정의는 [docs/requirements/요구사항.md](../requirements/요구사항.md)의
용어와 비즈니스 규칙(BR-n)에서 가져오고, 코드의 클래스·메서드 이름은 용어집을 따른다.
코드가 용어집과 다르면 코드를 고칠 대상으로 본다.

컨텍스트별 용어 사전은 **각 도메인 패키지 아래에 둔다.** 용어는 그 용어를 쓰는 코드
옆에 있어야 코드와 함께 읽히고, 코드가 바뀔 때 함께 바뀐다. 이 문서에는 컨텍스트를
가로지르는 단어들만 남긴다 — **같은 단어라도 컨텍스트가 다르면 다른 개념**이다.

## 컨텍스트별 용어 사전

| 컨텍스트 | 역할 | 위치 |
|---|---|---|
| order (주문) | Core | [src/main/java/nextstep/order/GLOSSARY.md](../../src/main/java/nextstep/order/GLOSSARY.md) |
| coupon (쿠폰) | Supporting | [src/main/java/nextstep/coupon/GLOSSARY.md](../../src/main/java/nextstep/coupon/GLOSSARY.md) |
| member (회원) | Supporting | [src/main/java/nextstep/member/GLOSSARY.md](../../src/main/java/nextstep/member/GLOSSARY.md) |
| product (상품) | Supporting | [src/main/java/nextstep/product/GLOSSARY.md](../../src/main/java/nextstep/product/GLOSSARY.md) |

## 컨텍스트를 가로지르는 단어들 (주의!)

| 단어 | member에서 | product에서 | coupon에서 | order에서 |
|---|---|---|---|---|
| 등급 | 회원의 **현재** 등급. 바뀐다 (BR-2) | — | 사용 조건의 입력 (BR-15) | **주문 당시** 등급. 불변 스냅샷 (BR-3) |
| 가격 | — | **현재** 판매가. 운영자가 바꾼다 | — | **주문 당시** 가격. 주문 항목에 박제 (BR-7) |
| 쿠폰 | — | — | 등록·조회되는 **애그리거트** (code + 혜택) | 주문에 **적용한 기록** |
| 등록 | — | 운영자가 판매 상품을 올린다 (BR-4) | 운영자가 쿠폰을 만든다 (BR-8). **발급과 다르다** | — |
| 포인트 | 회원의 **변하는 잔액** (`Point`) | — | — | 주문에서 차감·적립된 **불변 기록** (usedPoints·earnedPoints) |