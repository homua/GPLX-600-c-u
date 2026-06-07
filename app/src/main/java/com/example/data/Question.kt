package com.example.data

data class Question(
    val id: Int,
    val content: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val category: String, // "Khái niệm", "Văn hóa", "Kỹ thuật", "Biển báo", "Sa hình"
    val isCritical: Boolean, // Câu hỏi điểm liệt
    val explanation: String,
    val licenses: List<String> = listOf("B1", "B2", "C")
)

object QuestionBank {
    val questions: List<Question> = listOf(
        // --- 1. Khái niệm & Quy tắc (Bao gồm câu hỏi điểm liệt) ---
        Question(
            id = 1,
            content = "Hành vi điều khiển xe cơ giới chạy quá tốc độ quy định, giành đường, vượt ẩu có bị nghiêm cấm hay không?",
            options = listOf(
                "1. Bị nghiêm cấm tuỳ từng trường hợp.",
                "2. Không bị nghiêm cấm.",
                "3. Bị nghiêm cấm."
            ),
            correctOptionIndex = 2,
            category = "Khái niệm",
            isCritical = true,
            explanation = "Đây là hành vi nguy hiểm cực kỳ dễ gây tai nạn giao thông nghiêm trọng và là hành vi bị pháp luật nghiêm cấm hoàn toàn trong mọi trường hợp (Câu hỏi điểm liệt)."
        ),
        Question(
            id = 2,
            content = "Người điều khiển xe mô tô, xe gắn máy, xe máy chuyên dùng có được phép sử dụng điện thoại di động khi đang tham gia giao thông không?",
            options = listOf(
                "1. Được sử dụng nếu có tai nghe.",
                "2. Không được phép.",
                "3. Được sử dụng trong trường hợp khẩn cấp."
            ),
            correctOptionIndex = 1,
            category = "Khái niệm",
            isCritical = true,
            explanation = "Không được phép sử dụng điện thoại cầm tay khi đang lái xe để tránh mất tập trung và gây mất an toàn (Câu hỏi điểm liệt)."
        ),
        Question(
            id = 3,
            content = "Khái niệm 'Phần đường xe chạy' được hiểu như thế nào là đúng?",
            options = listOf(
                "1. Là phần của đường bộ được dùng cho các phương tiện giao thông qua lại.",
                "2. Là phần đường bộ được dùng cho xe thô sơ qua lại.",
                "3. Là dải đất dọc hai bên đường để đảm bảo an toàn giao thông."
            ),
            correctOptionIndex = 0,
            category = "Khái niệm",
            isCritical = false,
            explanation = "Phần đường xe chạy là phần của đường bộ được dùng cho các phương tiện giao thông qua lại dải phân cách và hành lang an toàn."
        ),
        Question(
            id = 4,
            content = "Cuộc đua xe chỉ được thực hiện khi nào?",
            options = listOf(
                "1. Diễn ra trên đường phố vắng người.",
                "2. Được người dân xung quanh ủng hộ.",
                "3. Được cơ quan có thẩm quyền cấp phép."
            ),
            correctOptionIndex = 2,
            category = "Khái niệm",
            isCritical = true,
            explanation = "Đua xe phải được tổ chức hợp pháp bởi cơ quan chức năng kiểm soát điều kiện kỹ thuật và an toàn giao thông nghiêm ngặt (Câu hỏi điểm liệt)."
        ),
        Question(
            id = 5,
            content = "Người lái xe không được vượt xe khác khi gặp trường hợp nào dưới đây?",
            options = listOf(
                "1. Trên cầu hẹp có một làn xe; Nơi đường giao nhau, đường bộ giao nhau cùng mức với đường sắt.",
                "2. Trên cầu giao rộng có hai làn xe trở lên; Nơi đường nhánh giao nhau.",
                "3. Khi thời tiết khô ráo, tầm nhìn thoáng rộng."
            ),
            correctOptionIndex = 0,
            category = "Khái niệm",
            isCritical = true,
            explanation = "Không được vượt xe khác trên cầu hẹp có một làn xe hoặc nơi giao lộ giao cắt đường sắt vì không đảm bảo khoảng cách an toàn tránh va chạm đầu xe trực diện."
        ),

        // --- 2. Văn hóa & Đạo đức lái xe ---
        Question(
            id = 6,
            content = "Khi xảy ra tai nạn giao thông, người lái xe có mặt tại nơi xảy ra tai nạn phải thực hiện hành vi nào dưới đây?",
            options = listOf(
                "1. Giữ nguyên hiện trường, sơ cứu người bị nạn, báo tin ngay cho cơ quan công an.",
                "2. Nhanh chóng thu dọn hiện trường và rời đi để tránh tắc đường.",
                "3. Chụp ảnh hiện trường rồi bỏ đi."
            ),
            correctOptionIndex = 0,
            category = "Văn hóa",
            isCritical = false,
            explanation = "Cần giữ nguyên hiện trường lái xe gây tai nạn phục vụ công tác điều tra và ưu tiên cứu giúp người bị nạn."
        ),
        Question(
            id = 7,
            content = "Khi điều khiển xe trên đường, người lái xe phải có văn hóa giao thông thể hiện như thế nào?",
            options = listOf(
                "1. Điều khiển xe đi bên phải theo chiều đi của mình, đi đúng làn đường quy định, đã uống rượu bia thì không lái xe.",
                "2. Nháy pha liên tục để xin vượt gấp.",
                "3. Bấm còi inh ỏi bắt các phương tiện thô sơ phải dạt vào lề."
            ),
            correctOptionIndex = 0,
            category = "Văn hóa",
            isCritical = false,
            explanation = "Văn hóa giao thông đòi hỏi ý thức tự giác tuân thủ luật lệ, nhường nhịn và đặc biệt chấp hành khẩu hiệu 'Đã uống rượu bia - Không lái xe'."
        ),

        // --- 3. Kỹ thuật lái xe & Cấu tạo oto ---
        Question(
            id = 8,
            content = "Khi xuống dốc cao, người lái xe cần thực hiện thao tác nào để vận hành xe số sàn một cách an toàn?",
            options = listOf(
                "1. Về số thấp (số 1 hoặc số 2), kết hợp phanh chân và nhả côn từ từ để kìm hãm tốc độ.",
                "2. Về số N (số trung gian hoặc số không), đạp côn và phanh liên tục.",
                "3. Tắt máy và để xe tự trôi theo quán tính."
            ),
            correctOptionIndex = 0,
            category = "Kỹ thuật",
            isCritical = true,
            explanation = "Về số thấp giúp tận dụng lực phanh trì của động cơ (Engine braking), tránh làm nóng phanh chân quá mức gây cháy má phanh hoặc mất phanh hoàn toàn (Câu hỏi điểm liệt)."
        ),
        Question(
            id = 9,
            content = "Khi khởi hành ô tô số tự động trên đường bằng phẳng, người lái xe phải thực hiện những thao tác nào?",
            options = listOf(
                "1. Đạp phanh chân, chuyển cần số sang vị trí D, nhả phanh tay, nhả phanh chân từ từ để xe di chuyển rồi đạp ga.",
                "2. Nhấn ga thật mạnh trước rồi mới chuyển số sang vị trí D.",
                "3. Không cần đạp phanh chân, chỉ cần kéo phanh tay rồ ga."
            ),
            correctOptionIndex = 0,
            category = "Kỹ thuật",
            isCritical = false,
            explanation = "Khởi hành xe số tự động cần đảm bảo kiểm soát động cơ bằng phanh chân trước khi vào số D để xe không bị vọt ga đột ngột mất an toàn."
        ),
        Question(
            id = 10,
            content = "Công dụng của dầu bôi trơn đối với động cơ ô tô là gì?",
            options = listOf(
                "1. Bôi trơn các khớp bề mặt chuyển động, làm mát, làm kín, giảm gỉ sét và thu dọn mụi than bám bẩn.",
                "2. Giúp xe tăng tốc nhanh hơn nhờ giảm ma sát với lốp xe.",
                "3. Chuyển hóa hóa năng thành cơ năng sinh ra chuyển động cho trục khuỷu đột ngột lái."
            ),
            correctOptionIndex = 0,
            category = "Kỹ thuật",
            isCritical = false,
            explanation = "Dầu nhớt động cơ có nhiệm vụ cốt lõi là bôi trơn piston, trục khuỷu, giảm ma sát tạo độ mát chống quá nhiệt phá hỏng piston động cơ bán kỳ."
        ),

        // --- 4. Hệ thống biển báo giao thông ---
        Question(
            id = 11,
            content = "Biển báo hình tròn, viền đỏ, nền trắng, vẽ hình phương tiện bên trong màu đen được hiểu là loại biển gì?",
            options = listOf(
                "1. Biển báo cấm phương tiện đó lưu thông.",
                "2. Biển báo nguy hiểm báo trước tai nạn giao thông.",
                "3. Biển chỉ dẫn đường đi dành riêng cho phương tiện đó."
            ),
            correctOptionIndex = 0,
            category = "Biển báo",
            isCritical = false,
            explanation = "Biển tròn viền đỏ nền trắng là nhóm biển báo cấm (ví dụ: Biển cấm rẽ, cấm ô tô, cấm xe máy vượt)."
        ),
        Question(
            id = 12,
            content = "Biển báo hình tam giác đều, viền đỏ, nền vàng, hình vẽ màu đen bên trong báo hiệu điều gì?",
            options = listOf(
                "1. Biển báo hiệu nguy hiểm báo trước các tình huống rủi ro phía trước để lái xe giảm tốc độ.",
                "2. Biển hiệu lệnh phải thi hành ngay lập tức.",
                "3. Biển cấm tuyệt đối các xe cơ giới đi qua."
            ),
            correctOptionIndex = 0,
            category = "Biển báo",
            isCritical = false,
            explanation = "Hình tam giác đều viền đỏ nền vàng là đặc trưng của biển báo nguy hiểm (như đường trơn, sạt lở, giao cắt đường sắt)."
        ),
        Question(
            id = 13,
            content = "Biển báo hình tròn nền xanh lam có hình vẽ màu trắng bên trong là biển gì?",
            options = listOf(
                "1. Biển hiệu lệnh bắt buộc người lái xe phải chấp hành (ví dụ: Phải đi thẳng, rẽ phải...).",
                "2. Biển báo cấm xe đi ngược chiều.",
                "3. Biển báo chỉ dẫn thông tin địa lý du lịch hành lý."
            ),
            correctOptionIndex = 0,
            category = "Biển báo",
            isCritical = false,
            explanation = "Biển tròn nền xanh lam chứa hình vẽ màu trắng là biển hiệu lệnh, bắt buộc lái xe tuân thủ chỉ thị trên biển."
        ),

        // --- 5. Sa hình giao thông ---
        Question(
            id = 14,
            content = "Thứ tự các xe đi như thế nào là đúng quy tắc giao thông khi gặp Ngã tư có xe ưu tiên?",
            options = listOf(
                "1. Xe cứu thương -> Xe công an -> Xe con của bạn.",
                "2. Xe công an -> Xe cứu thương -> Xe con của bạn.",
                "3. Xe con của bạn -> Xe công an -> Xe cứu thương."
            ),
            correctOptionIndex = 1,
            category = "Sa hình",
            isCritical = false,
            explanation = "Theo thứ tự ưu tiên của xe đặc chủng: Hỏa (Cứu hỏa) -> Sự (Quân sự) -> Công (Công an) -> Y (Cứu thương). Xe công an đi trước xe cứu thương."
        ),
        Question(
            id = 15,
            content = "Tại ngã tư không có vòng xuyến, các xe có thứ tự ưu tiên nhường đường bên phải như thế nào?",
            options = listOf(
                "1. Xe nào có phía bên phải trống không có xe khác (hoặc rẻ trước) thì được quyền đi trước.",
                "2. Xe tải lớn đi trước xe ô tô con do trọng tải lớn hơn bảo vệ.",
                "3. Xe rẽ trái luôn luôn được đi trước xe đi thẳng."
            ),
            correctOptionIndex = 0,
            category = "Sa hình",
            isCritical = false,
            explanation = "Quy tắc nhường đường bên phải: Tại giao lộ không có vòng xuyến và không có biển ưu tiên, xe nào bên phải trống thì được quyền đi trước."
        )
    )
}
