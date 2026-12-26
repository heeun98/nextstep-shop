# 포인트 API 계약

포인트 적립과 사용(docs/requirements/포인트 적립과 사용.md) 기준.
포인트 지급 API는 없다 — 인수 테스트의 Given에서는 헬퍼로 직접 저장한다.

## POST /orders — 주문 (기존 API에 필드 추가)

요청 본문:

```json
{
  "memberId": 1,
  "productIds": [1],
  "quantities": [2],
  "couponCode": "WELCOME3000",
  "usePoints": 5000
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| usePoints | int, **선택(신규)** | 사용 포인트. 0이거나 100의 배수, 보유 포인트 이하여야 한다. **생략하면 0** — 포인트를 쓰지 않는 주문이다 |

그 외 필드는 기존과 같다.

응답 `200 OK`:

```json
{
  "total": 52000,
  "usedPoints": 5000,
  "earnedPoints": 1040
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| total | int | 결제 금액. 포인트 차감 후 최종 금액 (BR-10) |
| usedPoints | int, **신규** | 차감 포인트 = min(사용 포인트, 포인트 적용 전 금액) (BR-9) |
| earnedPoints | int, **신규** | 적립 포인트 = (결제 금액 − 배송비) × 등급 적립률, 1포인트 미만 버림 (BR-2) |

- `400 Bad Request` — 사용 포인트가 보유 포인트 초과(EX-1), 100의 배수가
  아님(EX-2)일 때. 본문은 `ErrorResponse`: `{"message": "<거절 사유>"}`.
  거절된 주문은 재고·결제·포인트를 바꾸지 않는다 (BR-12).

## GET /members/{id}/points — 보유 포인트 조회 (신규)

응답 `200 OK`:

```json
{
  "points": 1500
}
```

- `400 Bad Request` — 존재하지 않는 회원(EX-3). 본문은 `ErrorResponse`.