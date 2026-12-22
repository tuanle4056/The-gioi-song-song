/** Việc làng: 0 nhặt đồ, 1 xây/sửa (mini game), 2 đánh chung. */
public class Jobs {
    // {loại, map, chỉ tiêu, phụ (mini game hoặc nhân vật đi cùng)}
    public static final int[][] J = {
        {0,4,5,0}, {1,3,4,0}, {2,0,6,4}, {1,8,8,3}, {0,15,5,0}, {1,13,10,2}, {2,0,8,5}, {1,12,6,0}, {0,14,5,0}, {2,0,10,2}
    };
    public static final String[] TITLE = {
        "Hái thuốc trong rừng", "Đắp lại con đê", "Đi cùng Bạn học", "Sửa giường trạm y tế", "Nhặt ván thuyền",
        "Sửa máy nhà máy", "Tuần tra cùng Cảnh sát", "Dựng lại sạp chợ", "Gom quặng hầm mỏ", "Đi cùng GVCN"
    };
    // lý do ~ Tuấn hỏi ~ lời nhờ ~ Tuấn nhận
    public static final String[] STORY = {
        "Trạm xá hết lá thuốc.~Lá mọc ở đâu ạ?~Trong rừng rậm, cháu hái 5 bó.~Cháu đi ngay.",
        "Con đê nứt sau trận quái.~Cháu đắp được không ạ?~Ra đê xếp đá cho khít, đủ 4 hàng.~Để cháu làm.",
        "Bạn học muốn luyện gan.~Cậu ấy muốn đi cùng cháu ạ?~Phải, thắng cùng nhau 6 trận.~Vâng ạ.",
        "Giường bệnh gãy cả rồi.~Cần sửa gấp không ạ?~Đến trạm y tế đóng đinh đúng nhịp 8 lần.~Cháu đi đây.",
        "Thuyền cá bị đánh vỡ.~Ván trôi đi đâu ạ?~Dạt ở bờ biển, cháu nhặt 5 tấm.~Cháu rõ rồi.",
        "Máy xay gạo đứng im.~Cháu không rành máy lắm.~Đến nhà máy, gạt cần đúng thứ tự 10 lần.~Cháu sẽ thử.",
        "Đồn thiếu người đi tuần.~Cháu đi cùng chú cảnh sát ạ?~Đúng, thắng 8 trận.~Cháu sẵn sàng.",
        "Sạp chợ đổ nát.~Bà con chưa bán được ạ?~Cháu ra chợ xếp gỗ, đủ 6 hàng.~Vâng, cháu làm ngay.",
        "Thợ rèn cần quặng.~Trong hầm mỏ phải không ạ?~Ừ, nhặt đủ 5 cục.~Cháu đi lấy.",
        "Thầy muốn đi thực chiến cùng cháu.~Vinh dự quá ạ.~Thắng cùng thầy 10 trận.~Vâng thưa trưởng thôn."
    };
}
