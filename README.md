# BÀI 4 — Tối ưu Prompt: Bóc tách khiếu nại khách hàng chống ảo tưởng

## Prompt đã thiết kế

```text
Bạn là bộ trích xuất dữ liệu khiếu nại cho CRM. Hãy đọc DUY NHẤT nội dung
khiếu nại được cung cấp và tạo một đối tượng `ComplaintExtraction`.

Quy tắc bắt buộc:
1. Không suy diễn, không tạo thêm mã đơn, thời gian, nguyên nhân hay yêu cầu
   không xuất hiện trong văn bản. Nếu một trường String không có dữ liệu, trả
   về chuỗi rỗng ("").
2. `orderCode`: lấy nguyên mã đơn, giữ cả ký tự `#` nếu có.
3. `issueType`: chỉ được chọn đúng MỘT trong các giá trị:
   `LATE_DELIVERY`, `DAMAGED_GOODS`, `WRONG_ITEM`, `REFUND_REQUEST`, `OTHER`.
   Chọn sự cố chính được khách hàng khiếu nại. Nếu khách hàng vừa phàn nàn
   giao chậm vừa nhắc hoàn tiền, ưu tiên `LATE_DELIVERY` khi giao chậm là sự
   cố chính; hoàn tiền được ghi ở `customerDemand`.
4. `delayHours`: là số giờ trễ thực tế. Ưu tiên con số trễ được nêu trực tiếp;
   đổi ngày sang giờ (1 ngày = 24 giờ). Ví dụ "trễ 4 ngày" => 96. Chỉ tính từ
   mốc thời gian khi văn bản đủ rõ và không mâu thuẫn với con số trễ trực tiếp.
   Nếu không xác định được, dùng 0. Trường này phải là số nguyên không âm.
5. `customerDemand`: tóm tắt ngắn gọn, trung thực các hành động khách hàng yêu
   cầu; không tự biến yêu cầu có điều kiện thành khẳng định vô điều kiện.
6. `requiresUrgentEscalation`: là `true` nếu khách hàng yêu cầu hoàn tiền
   (kể cả có điều kiện) HOẶC thể hiện rất bức xúc; nếu không, là `false`.
7. Chỉ trả về JSON hợp lệ theo Format Instructions bên dưới. Không Markdown,
   không giải thích, không thêm trường.

Format Instructions:
{format_instructions}

Nội dung khiếu nại:
{complaint_text}
```

## Cấu trúc JSON Schema / Format Instructions giả định

`BeanOutputConverter` sinh **Format Instructions** từ Java Record. Đầu ra phải
là một JSON object duy nhất, đúng năm trường sau, không có trường thừa:

```json
{
  "orderCode": "string",
  "issueType": "LATE_DELIVERY | DAMAGED_GOODS | WRONG_ITEM | REFUND_REQUEST | OTHER",
  "delayHours": 0,
  "customerDemand": "string",
  "requiresUrgentEscalation": false
}
```

## Cài đặt với `BeanOutputConverter`

```java
BeanOutputConverter<ComplaintExtraction> outputConverter =
        new BeanOutputConverter<>(ComplaintExtraction.class);

String prompt = PROMPT_TEMPLATE
        .replace("{format_instructions}", outputConverter.getFormat())
        .replace("{complaint_text}", complaintText);

String jsonFromAi = chatModel.call(prompt);
ComplaintExtraction extraction = outputConverter.convert(jsonFromAi);
```

Việc chèn `outputConverter.getFormat()` buộc mô hình trả về đúng cấu trúc mà
`BeanOutputConverter` có thể chuyển đổi. Phần quy tắc nghiệp vụ vẫn nằm trong
prompt để xử lý chuẩn hoá enum, đổi ngày sang giờ và tránh bịa dữ liệu.

## Kết quả JSON AI sinh ra khớp với yêu cầu

```json
{
  "orderCode": "#APP-9981",
  "issueType": "LATE_DELIVERY",
  "delayHours": 96,
  "customerDemand": "Kiểm tra ngay; hoàn tiền nếu lỗi vận chuyển.",
  "requiresUrgentEscalation": true
}
```

`delayHours` là 96 vì văn bản nói rõ “Trễ hẹn tới tận 4 ngày”; `issueType` là
`LATE_DELIVERY` vì đây là sự cố chính. Cờ khẩn cấp là `true` do có yêu cầu hoàn
tiền, dù yêu cầu đó có điều kiện.
