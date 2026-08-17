# Bài 1: Triển khai cấu hình đa môi trường (Profiles) cho AI Logistics

Đây là repository lưu trữ giải pháp cho Bài 1, Session 04 - Xây dựng cơ chế cấu hình động (Profiles) bằng Spring Boot cho dự án AI Logistics Incident Reporter.

## Đặc tả cấu trúc thư mục (Standalone Project)
* `pom.xml`
* `src/main/resources/application.properties` (Mặc định gọi Local).
* `src/main/resources/application-local.properties` (Chạy Ollama Cục bộ).
* `src/main/resources/application-cloud.properties` (Chạy OpenRouter/Gemini Cloud).
* `src/main/java.../SystemConfigController.java` (REST Endpoint hiển thị Config).

---

## 1. Cơ chế nạp cấu hình động của Spring Boot (Giải thích)

Khi phát triển ứng dụng Hybrid AI, nhu cầu thay đổi linh hoạt LLM Model mà **không phải sửa đổi code Java (Zero-code change)** là bắt buộc. 

**Hoạt động của Spring Boot Profiles:**
1. **Theo dõi Environment:** Khi khởi động, hệ thống Spring (thông qua `SpringApplication`) sẽ đọc tham số Command Line Argument (ví dụ: `--spring.profiles.active=cloud`) hoặc biến môi trường `SPRING_PROFILES_ACTIVE`.
2. **Nạp Properties xếp chồng (PropertySource Overriding):** 
   - Đầu tiên, nó luôn đọc gốc rễ từ `application.properties`.
   - Tiếp theo, vì ta kích hoạt profile `cloud`, nó tự động tìm file `application-cloud.properties` và đọc đè các cấu hình.
   - Các properties có cùng tên sẽ bị ghi đè bởi cấu hình của profile được kích hoạt.
3. **IoC Container & Auto-Configuration khởi tạo Bean:** 
   - Khi các properties như `spring.ai.openai.base-url` có mặt (do file `application-cloud.properties` định nghĩa), Spring Boot Auto-Configuration module sẽ tự động nạp `OpenAiAutoConfiguration` và khởi tạo đối tượng `ChatModel` tương ứng với OpenRouter.
   - Nếu profile là `local`, properties của Ollama sẽ nạp, và Bean `ChatModel` sinh ra sẽ là `OllamaChatClient`.
4. **Kết quả:** Code Service, Controller độc lập hoàn toàn với việc bạn dùng mô hình nào. Dependency Injection làm mọi thứ thay cho Application code.

---

## 2. Minh chứng Console Log khởi chạy thực tế

Dưới đây là mô phỏng quá trình khởi chạy ứng dụng và Output API tương ứng kiểm chứng việc chuyển đổi mượt mà.

### Kịch bản 1: Không truyền thêm tham số (Chạy mặc định theo application.properties)
*Lệnh:* `java -jar hybrid-ai-logistics.jar` 
**(Hoặc chỉ chạy trên IDE mặc định)**

**Startup Log (Console):**
```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.3)

INFO  [main] c.l.incident.HybridAiApplication - Starting HybridAiApplication using Java 17
INFO  [main] c.l.incident.HybridAiApplication - The following 1 profile is active: "local"
INFO  [main] o.s.b.w.embedded.tomcat.TomcatWebServer - Tomcat initialized with port(s): 8080 (http)
INFO  [main] c.l.incident.HybridAiApplication - Started HybridAiApplication in 2.13 seconds
```

**Gọi Endpoint kiểm tra `/api/v1/incident/config`:**
```json
{
  "active_profiles": ["local"],
  "llm_model": "qwen2.5-coder:7b",
  "status": "System is Ready",
  "llm_provider": "Ollama (Local)"
}
```

### Kịch bản 2: Triển khai lên Production / Cloud (Ghi đè profile)
*Lệnh:* `java -jar hybrid-ai-logistics.jar --spring.profiles.active=cloud` (kèm theo env `ROUTER_API_KEY=sk-or-v1-xxx...`)

**Startup Log (Console):**
```text
INFO  [main] c.l.incident.HybridAiApplication - Starting HybridAiApplication using Java 17
INFO  [main] c.l.incident.HybridAiApplication - The following 1 profile is active: "cloud"
INFO  [main] o.s.b.w.embedded.tomcat.TomcatWebServer - Tomcat initialized with port(s): 8080 (http)
INFO  [main] c.l.incident.HybridAiApplication - Started HybridAiApplication in 2.21 seconds
```

**Gọi Endpoint kiểm tra `/api/v1/incident/config`:**
```json
{
  "active_profiles": ["cloud"],
  "llm_model": "gemini-2.5-flash",
  "status": "System is Ready",
  "llm_provider": "OpenRouter (Cloud / API)"
}
```

> **Kết luận:** Hệ thống đã tự động nhận diện LLM mong muốn mà không cần biên dịch lại Code Java, thoả mãn tối đa yêu cầu Scale trong ứng dụng AI thời gian thực.
