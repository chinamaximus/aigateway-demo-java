# AI Gateway Finance Demo - Java

金融场景 HTTP 微服务（Java Spring Boot），演示通过 AI 网关零代码转为 MCP Tools。

## API 列表

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/actuator/health` | 健康检查 |
| GET | `/api/market/quote/{symbol}` | 查询股票/加密货币行情 |
| GET | `/api/market/summary` | 市场大盘概览 |
| POST | `/api/market/currency/convert` | 货币换算 |
| GET | `/api/portfolio/{userId}` | 查询用户投资组合 |
| POST | `/api/portfolio/{userId}/trade` | 执行买入/卖出 |
| POST | `/api/risk/var` | 计算 VaR（在险价值） |
| POST | `/api/risk/exposure` | 投资组合敞口分析 |

支持的股票代码：`AAPL` / `TSLA` / `BABA` / `600519` / `000001` / `BTC`

## 本地启动

```bash
mvn spring-boot:run
```

访问文档：`http://localhost:8080/swagger-ui.html`

## Docker（多阶段构建）

```bash
docker build -t aigateway-finance-demo-java:0.0.1 .
docker run -p 8080:8080 aigateway-finance-demo-java:0.0.1
```

## K8s 部署

```bash
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
```

## 技术栈

- Java 17
- Spring Boot 3.2.5
- Spring Web + Actuator
