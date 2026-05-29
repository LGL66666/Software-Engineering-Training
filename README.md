# 鍩轰簬 Spring Boot 鐨勭ぞ鍖哄洟璐鐞嗙郴缁?
杩欐槸涓€涓ぞ鍖哄洟璐鐞嗙郴缁熼」鐩€傚綋鍓嶅凡缁忓畬鎴愬悗绔?MVP銆佹暟鎹簱鎸佷箙鍖栥€佺櫥褰曟潈闄愭帶鍒躲€佽鍗?娲诲姩鐘舵€佹祦杞皝瑁呫€佹ā鎷熸敮浠樿褰曘€佸井淇″皬绋嬪簭鐧诲綍閫傞厤灞傘€丵uartz 鑷姩浣ｉ噾缁撶畻锛屼互鍙婅交閲?Web UI銆?
## 褰撳墠杩涘害

- Spring Boot 鍚庣椤圭洰楠ㄦ灦
- 閫氱敤鎺ュ彛杩斿洖缁撴瀯鍜屽紓甯稿鐞?- 绠＄悊绔帴鍙ｏ細鍟嗗搧銆佸洟璐椿鍔ㄣ€佷剑閲戣鍒欍€佷剑閲戠粨绠?- 鐢ㄦ埛绔帴鍙ｏ細鏌ョ湅鍥㈣喘銆佷笅鍗曘€佷粯娆俱€佹煡鐪嬭鍗?- 鍥㈤暱绔帴鍙ｏ細鏌ョ湅鎺ㄥ箍璁㈠崟銆佹牳閿€璁㈠崟銆佹煡鐪嬩剑閲?- 鏀寔鍏ㄩ浠樻鍜屽畾閲戝姞灏炬涓ょ浠樻妯″紡
- 宸插姞鍏?MyBatis-Plus銆丮ySQL 椹卞姩銆丮apper 鎺ュ彛鍜屽缓琛ㄨ剼鏈?- 鏈嶅姟灞傚凡浠庡唴瀛?Map 鏀逛负 Mapper 鏁版嵁搴撹鍐?- 宸插姞鍏ヨ鍗曠姸鎬佹満锛岀粺涓€绠＄悊浠樻銆佹牳閿€銆佸畬鎴愮瓑鐘舵€佹祦杞?- 宸插姞鍏ユ椿鍔ㄧ姸鎬佹満锛屾寜娲诲姩璧锋鏃堕棿鑷姩鍒锋柊鏈紑濮嬨€佽繘琛屼腑銆佸凡缁撴潫鐘舵€?- 宸插姞鍏?Quartz 瀹氭椂浠诲姟锛岃嚜鍔ㄦ壂鎻忓苟缁撶畻鍙粨绠椾剑閲?- 宸插姞鍏ョ鐞嗗憳銆佸洟闀裤€佺敤鎴蜂笁绫昏处鍙风櫥褰曞拰鎺ュ彛鏉冮檺鎺у埗
- 宸插姞鍏ユā鎷熸敮浠樻湇鍔″拰鏀粯璁板綍鏌ヨ
- 宸插姞鍏ュ井淇″皬绋嬪簭鐧诲綍閫傞厤鎺ュ彛锛岄粯璁ゅ叧闂紝閰嶇疆鍚庡彲鍚敤
- 宸插姞鍏ュ晢鍝佸浘鐗囥€佹弿杩般€佷笂涓嬫灦鐘舵€侊紝娲诲姩璇︽儏銆侀檺璐€佹垚鍥汉鏁板拰鎵嬪姩鍏抽棴
- 宸插姞鍏ヨ鍗曞彇娑堛€侀€€娆剧敵璇峰拰绠＄悊鍛橀€€娆惧鎵?- 宸插姞鍏ヨ鍗曡秴鏃惰嚜鍔ㄥ彇娑堬紙Quartz 姣忓垎閽熸壂鎻忥級銆佸簱瀛樺洖琛ャ€侀€€娆惧悗浣ｉ噾鍐叉
- 宸插姞鍏ョ櫥褰曢〉銆佺鐞嗙銆佺敤鎴风銆佸洟闀跨闈欐€侀〉闈?- 宸插姞鍏?Docker Compose 鍜?Windows 鏈湴鍚姩鑴氭湰

## 鎶€鏈爤

- Java 17
- Spring Boot 2.7.18
- Maven
- MyBatis-Plus 3.5.9
- MySQL 8.x
- Quartz
- wx-java-miniapp
- H2 娴嬭瘯鏁版嵁搴?- JUnit 5

## 鏁版嵁搴撳噯澶?
鍏堝垱寤烘暟鎹簱锛?
```sql
CREATE DATABASE IF NOT EXISTS group_buy
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

鐒跺悗鍦?`group_buy` 鏁版嵁搴撲腑鎵ц锛?
```text
src/main/resources/schema.sql
```

濡傛灉浣犲凡缁忔墽琛岃繃鏃х増寤鸿〃鑴氭湰锛屽彧闇€瑕佽ˉ鎵ц涓€娆★細

```text
docs/migration-v2.sql
```

濡傛灉鏄粠 v2 鍗囩骇锛屾墽琛岋細

```text
docs/migration-v3.sql
```

濡傛灉鏄粠 v3 鍗囩骇锛屾墽琛岋細

```text
docs/migration-v4.sql
```

榛樿杩炴帴閰嶇疆鍦?`src/main/resources/application.yml`锛屾敮鎸侀€氳繃鐜鍙橀噺瑕嗙洊锛?
```yaml
spring:
  datasource:
    url: ${GROUP_BUY_DB_URL:jdbc:mysql://localhost:3306/group_buy?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false}
    username: ${GROUP_BUY_DB_USERNAME:root}
    password: ${GROUP_BUY_DB_PASSWORD:}
```

鏈湴杩愯鍓嶅缓璁缃?`GROUP_BUY_DB_PASSWORD`锛屾垨鍙傝€?`src/main/resources/application-dev.yml.example` 鍒涘缓鏈湴寮€鍙戦厤缃€?
涔熷彲浠ョ敤 Docker Compose 鍚姩 MySQL 8锛?
```bash
docker compose up -d mysql
```

棣栨鍚姩浼氳嚜鍔ㄦ寕杞芥墽琛?`src/main/resources/schema.sql`銆傚鏋滄槸鏃ф暟鎹簱鍗囩骇锛屽彧鎵ц涓€娆?`docs/migration-v2.sql`銆?
## 榛樿璐﹀彿

鎵ц `schema.sql` 鍚庝細鍐欏叆涓夌被婕旂ず璐﹀彿锛?
| 瑙掕壊 | 鐢ㄦ埛鍚?| 瀵嗙爜 | 榛樿 ID |
| --- | --- | --- | --- |
| 绠＄悊鍛?| `admin` | `admin123` | `1` |
| 鍥㈤暱 | `leader` | `leader123` | `10` |
| 鐢ㄦ埛 | `user` | `user123` | `100` |

鐧诲綍鎺ュ彛锛?
```text
POST /api/auth/login
```

鐧诲綍鎴愬姛鍚庯紝灏嗚繑鍥炵殑 `token` 鏀惧埌鍚庣画璇锋眰澶达細

```text
Authorization: Bearer <token>
```

寰俊灏忕▼搴忕櫥褰曟帴鍙ｏ細

```text
POST /api/auth/wx-login
```

榛樿鍏抽棴锛屽闇€鍚敤锛岄渶瑕佸湪 `application.yml` 閰嶇疆锛?
```yaml
group-buy:
  wx:
    miniapp:
      enabled: true
      appid: your-appid
      secret: your-secret
```

鐩稿叧鏁忔劅閰嶇疆涔熷彲浠ヤ娇鐢ㄧ幆澧冨彉閲忥細`GROUP_BUY_WX_MINIAPP_APPID`銆乣GROUP_BUY_WX_MINIAPP_SECRET`銆?
寰俊鏀粯鍥炶皟榛樿鍏抽棴锛屽闇€鎺ュ叆鐪熷疄寰俊鏀粯 V3 鍥炶皟锛岄渶瑕侀厤缃細

```yaml
group-buy:
  wechat-pay:
    enabled: true
    appid: your-appid
    merchant-id: your-merchant-id
    merchant-serial-no: your-merchant-serial-no
    api-v3-key: your-api-v3-key
    private-key-path: /path/to/apiclient_key.pem
    notify-url: https://your-domain/api/pay/wechat/notify
```

涔熷彲浠ヤ娇鐢ㄧ幆澧冨彉閲忥細`GROUP_BUY_WECHAT_PAY_APPID`銆乣GROUP_BUY_WECHAT_PAY_MERCHANT_ID`銆乣GROUP_BUY_WECHAT_PAY_MERCHANT_SERIAL_NO`銆乣GROUP_BUY_WECHAT_PAY_API_V3_KEY`銆乣GROUP_BUY_WECHAT_PAY_PRIVATE_KEY_PATH`銆乣GROUP_BUY_WECHAT_PAY_NOTIFY_URL`銆?
鍥炶皟鍏ュ彛锛?
```text
POST /api/pay/wechat/notify
```

寰俊鏀粯鍥炶皟楠岀鍜岃В瀵嗙敱 SDK 瀹屾垚銆傚洖璋冧細鏍￠獙鏀粯閲戦锛屽苟閫氳繃 `attach` 涓殑璁㈠崟 ID 鎴?`GB-璁㈠崟ID-...` 鏍煎紡鐨?`out_trade_no` 鎺ㄨ繘璁㈠崟鐘舵€併€?
## 瀹氭椂浠诲姟閰嶇疆

绯荤粺鍖呭惈涓や釜瀹氭椂浠诲姟锛?
**浣ｉ噾缁撶畻**锛氶粯璁ゆ瘡 10 鍒嗛挓鎵弿骞剁粨绠楀彲缁撶畻浣ｉ噾锛?
```yaml
group-buy:
  commission-settlement:
    enabled: true
    cron: 0 0/10 * * * ?
```

**璁㈠崟瓒呮椂鍙栨秷**锛氶粯璁ゆ瘡鍒嗛挓鎵弿瓒呮椂鏈粯娆捐鍗曞苟鑷姩鍙栨秷锛堝悓鏃跺洖琛ュ簱瀛橈級锛?
```yaml
group-buy:
  order:
    timeout-minutes: 30
  order-timeout:
    enabled: true
    cron: 0 * * * * ?
```

濡傞渶鍏抽棴鑷姩缁撶畻鎴栬秴鏃跺彇娑堬紝鍙皢瀵瑰簲 `enabled` 鏀逛负 `false`锛屼粛鐒跺彲浠ラ€氳繃绠＄悊绔帴鍙ｆ墜鍔ㄨЕ鍙戙€?
## 杩愯椤圭洰

```bash
mvn spring-boot:run
```

Windows 涔熷彲浠ヨ繍琛岋細

```bat
run-dev.bat
```

鍚姩鍚庢帴鍙ｅ湴鍧€锛?
```text
http://localhost:8080
```

椤甸潰鍏ュ彛锛?
```text
http://localhost:8080/login.html
http://localhost:8080/admin.html
http://localhost:8080/user.html
http://localhost:8080/leader.html
```

濡傛灉 Maven 渚濊禆涓嬭浇澶辫触锛屼紭鍏堟鏌ョ綉缁溿€佷唬鐞嗘垨 Maven 闀滃儚閰嶇疆銆?
## 鏍稿績涓氬姟娴佺▼

```text
绠＄悊鍛樺垱寤哄晢鍝?-> 绠＄悊鍛樺垱寤哄洟璐椿鍔?-> 鐢ㄦ埛鍙傚洟涓嬪崟
-> 鐢ㄦ埛浠樻
-> 鍥㈤暱鏍搁攢
-> 浣ｉ噾鍙樹负鍙粨绠?-> Quartz 鑷姩缁撶畻鎴栫鐞嗗憳鎵嬪姩缁撶畻
-> 璁㈠崟瀹屾垚
```

璁㈠崟鐘舵€佹祦杞細

```text
PENDING_PAYMENT
-> DEPOSIT_PAID锛堝畾閲戝熬娆炬ā寮忛浠樻锛?-> PAID
-> VERIFIED
-> COMPLETED
```

鍙栨秷鍜岄€€娆惧垎鏀細

```text
PENDING_PAYMENT -> CANCELLED
PAID/DEPOSIT_PAID -> REFUND_REQUESTED -> REFUNDED
```

娲诲姩鐘舵€佹祦杞細

```text
NOT_STARTED -> RUNNING -> ENDED
RUNNING -> CLOSED锛堢鐞嗗憳鎵嬪姩鍏抽棴锛?```

## 涓昏鎺ュ彛

绠＄悊绔細

- `POST /api/auth/login`
- `POST /api/auth/wx-login`
- `POST /api/admin/products`
- `GET /api/admin/products`
- `PUT /api/admin/products/{productId}/status`
- `POST /api/admin/activities`
- `GET /api/admin/activities`
- `POST /api/admin/activities/{activityId}/close`
- `PUT /api/admin/commission-rules/{productId}`
- `GET /api/admin/commissions`
- `POST /api/admin/commissions/settle`
- `GET /api/admin/payments`
- `GET /api/admin/orders?status=PAID`
- `GET /api/admin/refunds`
- `POST /api/admin/refunds/{refundId}/approve`
- `POST /api/admin/orders/cancel-timeout`

鐢ㄦ埛绔細

- `GET /api/user/activities`
- `POST /api/user/orders`
- `POST /api/user/orders/{orderId}/pay`
- `POST /api/user/orders/{orderId}/cancel`
- `POST /api/user/orders/{orderId}/refund`
- `GET /api/user/orders/{orderId}/payments`
- `GET /api/user/{userId}/orders`
- `GET /api/user/{userId}/refunds`

鍥㈤暱绔細

- `GET /api/leader/{leaderId}/orders?status=PAID`
- `POST /api/leader/orders/{orderId}/verify`
- `GET /api/leader/{leaderId}/commissions`

## 鎺ュ彛绀轰緥

鍙互鏌ョ湅锛?
```text
docs/api-examples.http
```

## 娴嬭瘯

椤圭洰鍖呭惈 H2 鍐呭瓨鏁版嵁搴撻泦鎴愭祴璇曪紝涓嶉渶瑕佹湰鏈?MySQL 鍗冲彲鎵ц鏍稿績娴佺▼楠岃瘉锛?
```bash
mvn test
```

褰撳墠娴嬭瘯瑕嗙洊鐧诲綍銆佹潈闄愩€佸畬鏁磋鍗曟祦銆佸畾閲戝熬娆炬敮浠樸€佹敮浠樿褰曘€佸彇娑堛€侀€€娆俱€佸晢鍝佷笅鏋躲€佹椿鍔ㄩ檺璐拰鐘舵€佹満銆?
## 瀹炶鎶ュ憡

瀹屾暣浜や粯璇存槑鍙互鏌ョ湅锛?
```text
docs/final-report.md
```

## 涓嬩竴闃舵寤鸿

1. ~~鎺ュ叆鐪熷疄寰俊鏀粯鍥炶皟锛岀敱鍥炶皟鎺ㄨ繘璁㈠崟鏀粯鐘舵€併€倊~锛堝凡瀹屾垚锛?2. ~~澧炲姞璁㈠崟瓒呮椂鍙栨秷銆佸簱瀛樺洖琛ャ€侀€€娆惧悗浣ｉ噾鍐叉绛夎竟鐣屽鐞嗐€倊~锛堝凡瀹屾垚锛?3. ~~鐢?Vue 鎴?React 閲嶆瀯鍓嶇椤甸潰锛屽鍔犲垎椤点€佺瓫閫夊拰鏇村畬鏁寸殑琛ㄥ崟鏍￠獙銆倊~锛堝凡瀹屾垚锛?4. ~~澧炲姞鍚庣鏈嶅姟 Dockerfile锛屽皢 MySQL 鍜屽簲鐢ㄦ湇鍔′竴璧风撼鍏?Compose銆倊~锛堝凡瀹屾垚锛?
