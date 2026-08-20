package com.it213.ss7.bt4;

/** Prompt template; replace the two placeholders before sending it to the model. */
public final class ComplaintPromptTemplate {

    private ComplaintPromptTemplate() {}

    public static final String TEMPLATE = """
            Bạn là bộ trích xuất dữ liệu khiếu nại cho CRM. Hãy đọc DUY NHẤT nội dung
            khiếu nại được cung cấp và tạo một đối tượng ComplaintExtraction.

            Quy tắc bắt buộc:
            1. Không suy diễn hoặc tạo thêm dữ liệu. String thiếu dữ liệu phải là chuỗi rỗng.
            2. orderCode: lấy nguyên mã đơn, giữ ký tự # nếu có.
            3. issueType chỉ được là LATE_DELIVERY, DAMAGED_GOODS, WRONG_ITEM,
               REFUND_REQUEST hoặc OTHER. Chọn sự cố chính. Nếu giao chậm là sự cố
               chính và hoàn tiền chỉ là yêu cầu, chọn LATE_DELIVERY.
            4. delayHours là số giờ trễ. Ưu tiên con số trễ nêu trực tiếp và đổi
               ngày sang giờ (1 ngày = 24 giờ). "trễ 4 ngày" nghĩa là 96. Không xác
               định được thì dùng 0; giá trị phải là số nguyên không âm.
            5. customerDemand tóm tắt ngắn gọn yêu cầu, giữ nguyên tính có điều kiện.
            6. requiresUrgentEscalation là true nếu yêu cầu hoàn tiền (kể cả có điều
               kiện) hoặc rất bức xúc; ngược lại là false.
            7. Chỉ trả về JSON hợp lệ theo Format Instructions, không Markdown hay giải thích.

            Format Instructions:
            {format_instructions}

            Nội dung khiếu nại:
            {complaint_text}
            """;
}
