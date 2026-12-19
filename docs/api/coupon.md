# 쿠폰 API 계약

할인 한도 정률 쿠폰(docs/requirements/할인 한도 정률 쿠폰.md) 기준.
주문 API(`POST /orders`)의 계약은 이 기능으로 바뀌지 않는다.

## POST /coupons — 쿠폰 등록

요청 본문:

```json
{
  "code": "CAP10K",
  "type": 2,
  "amount": 0,
  "rate": 20,
  "limit": 10000
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| code | string | 쿠폰 코드 |
| type | int | 1: 정액, 2: 정률, 3: 무료 배송 |
| amount | int | 정액 할인 금액(원). 정률·무료 배송은 0 |
| rate | int | 할인율(%). 정액·무료 배송은 0 |
| limit | int, **선택(신규)** | 할인 한도(원). 정률(type 2)에서만 의미가 있다. **생략하면 한도 없음** — 기존 정률 쿠폰과 같다 |

응답:

- `201 Created` — 등록 성공. 본문 없음.
- `400 Bad Request` — `limit`를 지정한 정률 쿠폰에서 할인율이 1 미만이거나
  100 초과(EX-1), 또는 `limit`가 1원 미만(EX-2)일 때.
  본문은 `ErrorResponse`: `{"message": "<거절 사유>"}`
- `limit`를 생략한 기존 쿠폰 등록에는 위 검증을 적용하지 않는다 (소급 금지).

## GET /coupons/{code} — 쿠폰 조회

응답 `200 OK`:

```json
{
  "id": 1,
  "code": "CAP10K",
  "type": 2,
  "amount": 0,
  "rate": 20,
  "limit": 10000
}
```

- `limit` **(신규)**: 할인 한도(원). 한도 없는 쿠폰은 `null`이다.
- 그 외 필드와 상태 코드는 기존과 같다.