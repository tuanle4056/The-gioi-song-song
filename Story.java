/**
 * Toàn bộ cốt truyện dạng dữ liệu.
 *
 * Mỗi kịch bản là một mảng chuỗi:
 *   "Tên|Lời thoại"   hội thoại (Tên để trống = lời dẫn)
 *   "@lệnh:tham số"   lệnh: flash, bg:n (0 cảnh,1 đen), map:id:x:y, st:n, join, leave,
 *                     helper:n, heal:phầnTrăm, love:0/1, battle:idBoss:kịchBảnSauKhiThắng, ending
 *
 * Giai đoạn truyện (st):
 *  0 mở đầu | 1 sân trường | 2 luyện tập | 3 con đê | 4 luyện một mình (Rừng Quỷ)
 *  5-8 bốn tướng | 9 Yêu Vương | 10 Yêu Vương Khổng Lồ | 11 kết thúc ngoài đời
 */
public class Story {
    public static final int LAIR_LV = 9; // cấp tối thiểu để vào Hang

    public static final int S_PROLOGUE = 0, S_SCHOOL = 1, S_TRAIN4 = 2, S_ASSAULT = 3, S_DIKE = 4, S_GOLAIR = 5,
            S_GEN1 = 6, S_GEN2 = 7, S_GEN3 = 8, S_GEN4 = 9, S_BOSS1 = 10, S_BOSS2 = 11, S_EPILOGUE = 12,
            S_END1 = 13, S_END2 = 14, S_LOVE = 15,
            S_T_GVCN1 = 16, S_T_BAN1 = 17, S_T_GVCN2 = 18, S_T_HT = 19, S_T_BAN2 = 20, S_T_CS = 21, S_T_FALL = 22;

    public static final String[][] S = {
        // 0 - MỞ ĐẦU
        {
            "|Tuấn là nam sinh lớp 12 trầm lặng, có phần nhút nhát. Cậu thầm thích Hoa, bạn cùng lớp, đã lâu nhưng chưa bao giờ đủ can đảm thổ lộ.",
            "|Hôm nay, một nhóm thanh niên to khỏe chặn đường Hoa để trêu ghẹo, bắt nạt.",
            "Tuấn|(Mình phải giúp cậu ấy... nhưng chân mình không nhúc nhích nổi...)",
            "Hoa|Tuấn... cứu tớ với...",
            "|Nỗi sợ khiến Tuấn chùn bước. Hoa bật khóc. May có người lớn đi ngang qua can thiệp, nhóm kia mới chịu bỏ đi.",
            "|Hoa quay sang nhìn Tuấn với ánh mắt thất vọng.",
            "|Tuấn lủi thủi đi về. Ánh mắt ấy ám ảnh, dằn vặt cậu đến mức quên cả nhìn đường.",
            "@flash",
            "|Một chiếc xe tải lao thẳng tới trước mặt!",
            "@bg:1",
            "|Trời tối sầm lại...",
            "@map:1:10:10",
            "@st:1",
            "@bg:0",
            "|Khi mở mắt, Tuấn thấy mình đang ở sân trường cùng bạn bè, bình yên như mọi ngày.",
            "|Mang theo sự áy náy, Tuấn muốn tìm Hoa để xin lỗi. (Hãy nói chuyện với Hoa)"
        },
        // 1 - SÂN TRƯỜNG: yêu ma tấn công, sức mạnh bùng phát, bị ép luyện tập
        {
            "Tuấn|Hoa, tớ xin lỗi... hôm trước tớ đã không dám bảo vệ cậu.",
            "Hoa|Hôm trước ư? Làm gì có chuyện đó. Cậu xin lỗi chuyện gì vậy?",
            "Tuấn|(Sao lại thế này...?)",
            "@flash",
            "|Bất ngờ, yêu ma quỷ quái từ đâu tràn vào sân trường, săn đuổi và bắt cóc học sinh để đem đi hiến tế.",
            "|Các thầy cô lập tức xông lên chống trả, cố dựng lá chắn bảo vệ học trò giữa cảnh hỗn loạn.",
            "Tuấn|Chuyện gì đang xảy ra vậy?!",
            "Hoa|Thế giới này vốn có những thứ như vậy. Theo lời tiên tri, sẽ có một người đủ mạnh xuất hiện ở đây để chấm dứt tất cả.",
            "Hoa|Vì thế quái vật liên tục tấn công trường và các vùng lân cận, dù chưa ai biết người đó là ai.",
            "GVCN|Sao em lại không biết? Ở đây ai cũng biết điều đó mà.",
            "Tuấn|Em... đầu óc em đang rối lắm. Mọi thứ khác hẳn thế giới của em.",
            "|Hoa khẽ mỉm cười, còn GVCN thì nhìn cậu đầy nghi hoặc.",
            "|Vài học sinh đã bị bắt đi để tế cho Yêu Vương thêm mạnh, đồng thời bọn quái cũng muốn dò ra người trong lời tiên tri để diệt từ sớm.",
            "|Cuộc chiến khốc liệt. Quái vật ngày càng đông, lực lượng bên ta tổn thất và suy yếu rõ rệt.",
            "|Đúng lúc căng thẳng nhất, một con quái vật lao thẳng về phía Hoa và Tuấn.",
            "Tuấn|Aaaa!",
            "@flash",
            "|Tuấn co rúm, theo phản xạ giơ tay ra đỡ. Một luồng sức mạnh bùng ra, quét sạch một phần tư quân số quái vật!",
            "|Mọi người sững sờ, rồi nhanh chóng chớp thời cơ tiến lên đánh lui bầy quái.",
            "@bg:1",
            "|Sau đó, Hoa, GVCN và thầy Hiệu trưởng gặp riêng Tuấn để hỏi về lai lịch.",
            "Tuấn|Em thật sự không biết chuyện gì cả. Em không phải người trong lời tiên tri... và em sợ lắm.",
            "Hiệu trưởng|Em chính là người mạnh nhất, là hy vọng của nhân loại. Hãy thử dùng sức mạnh xem.",
            "|Tuấn thử theo lời mọi người... nhưng không có chút năng lực nào.",
            "GVCN|Dù vậy, chúng tôi vẫn tin chắc đó là em. Hãy để chúng tôi huấn luyện em.",
            "Hiệu trưởng|Bọn quỷ đã thấy sức mạnh của em. Lần sau chúng sẽ đánh mạnh hơn, đông hơn để tiêu diệt em.",
            "|Tuấn miễn cưỡng đồng ý. Cậu chỉ muốn về thế giới cũ, nhiều lần muốn bỏ cuộc, nhưng Hoa luôn ở bên động viên, giúp đỡ.",
            "|Hai người dần có cảm tình với nhau.",
            "@join",
            "@helper:0",
            "@helper:2",
            "@st:2",
            "@map:2:2:9",
            "@bg:0",
            "|[Hoa gia nhập đội!] [Trợ giúp mới: GVCN, Bạn học] Trong trận, chọn Trợ giúp để nhờ họ (mỗi người 1 lần/trận).",
            "|Hãy luyện tập ở Bãi luyện tập: thắng 8 trận để mạnh lên."
        },
        // 2 - LUYỆN TẬP: thắng 4 trận
        {
            "Hiệu trưởng|Tuấn, em đang tiến bộ đấy. Cần thì thầy sẽ hỗ trợ em.",
            "Hoa|Cố lên Tuấn! Tụi mình cùng nhau mạnh lên nhé.",
            "@helper:1",
            "|[Trợ giúp mới: Hiệu trưởng - kết giới giảm sát thương]"
        },
        // 3 - TỔNG TẤN CÔNG: Tuấn bỏ chạy
        {
            "|Đến ngày bọn quái tổng tấn công, tất cả mọi người cùng chống trả. Tuấn cũng tham chiến nhưng chỉ đủ sức đánh quái nhỏ, có lúc còn phải để Hoa cứu giúp.",
            "|Rồi Yêu Vương xuất hiện. Sức mạnh của hắn quá vượt trội, mọi người chùn bước, tổn thất nặng nề.",
            "Yêu Vương|Hahaha! Người trong lời tiên tri đâu? Ra đây cho ta xem mặt!",
            "|Mọi người ngoái nhìn Tuấn với tia hy vọng cuối cùng.",
            "Tuấn|(Chân mình... không nhấc nổi... Mình sợ quá...)",
            "|Tuấn quay lưng bỏ chạy.",
            "|Mọi người kịp rút lui, nhưng không còn đặt hy vọng vào Tuấn nữa.",
            "GVCN|Chúng ta sẽ chuẩn bị lực lượng trong một tháng, rồi dồn tổng lực đánh vào sào huyệt Yêu Vương. Tuấn, em đi cùng hay không tùy em.",
            "Tuấn|...",
            "|Mọi người chia nhau đi tập hợp nhân lực. Tuấn lủi thủi đi về một mình trên con đê.",
            "@leave",
            "@st:3",
            "@map:3:2:5",
            "@bg:0",
            "|(Hãy đi dọc con đê về phía đông.)"
        },
        // 4 - CON ĐÊ: Hoa hy sinh, đám tang, quyết tâm
        {
            "|Hoa chạy đuổi theo Tuấn trên con đê.",
            "Hoa|Tuấn! Đợi đã! Đừng nản lòng, ai cũng sợ cả. Quan trọng là...",
            "|Bỗng sau lưng Tuấn, một con yêu quái lao ra, đâm kiếm thẳng về phía cậu.",
            "Hoa|Cẩn thận!",
            "|Hoa giật mạnh Tuấn để tránh nhát đâm, nhưng chính cô lại bị đâm trúng.",
            "|Hoa nằm trong vòng tay Tuấn, nhìn cậu yếu ớt, đưa tay chạm lên má cậu rồi nhắm mắt buông tay.",
            "Tuấn|Hoa... Hoa ơi!",
            "|Hai lần liên tiếp cậu không dám bảo vệ cô. Lần này cô đã hy sinh vì cậu.",
            "@flash",
            "@flash",
            "|Sức mạnh của Tuấn bộc phát, đánh tan con yêu quái trong chớp mắt.",
            "|Rồi Tuấn ngồi ôm Hoa mà khóc.",
            "@bg:1",
            "|Ngày hôm sau, tại đám tang của Hoa, GVCN, các bạn học và mọi người đến viếng thăm.",
            "|Tuấn đứng sau cùng, lặng lẽ khóc, răng nghiến chặt, tay nắm chặt, rồi quay đi.",
            "Tuấn|Mình sẽ đánh bại Yêu Vương. Vì Hoa... vì tất cả những người đã ngã xuống.",
            "|Từ hôm đó, Tuấn miệt mài luyện tập, bất kể ngày đêm, mưa nắng sương gió. Cảnh sát thành phố cũng cử người hỗ trợ lực lượng.",
            "@helper:3",
            "@st:4",
            "@map:4:2:12",
            "@bg:0",
            "|[Hoa đã rời đội.] [Trợ giúp mới: Cảnh sát - còi hú làm quái choáng]",
            "|Hãy luyện tập ở Rừng Quỷ đến Lv9, rồi tiến về phía đông tới Cổng Hang."
        },
        // 5 - VÀO HANG: cuộc tổng tấn công của mọi người thất bại
        {
            "|Một tháng sau, mọi người tập hợp đông đủ, nhưng vắng Tuấn.",
            "|Nghĩ rằng Tuấn sẽ không đến, họ bắt đầu cuộc tổng tấn công vào hang động sào huyệt Yêu Vương.",
            "|Qua ba ải đầu, mọi người vượt qua dễ dàng. Nhưng đến ải thứ tư, các tướng lĩnh của Yêu Vương ra tay, khiến cả đội bị thương nặng.",
            "Yêu Vương|Giao thằng nhóc đó ra đây thì ta tha cho!",
            "GVCN|Không bao giờ! Chúng tôi quyết chiến đến cùng!",
            "|Nhưng đám tướng quá mạnh. Phe ta bị đánh bại hoàn toàn... Mọi người đều hết hy vọng.",
            "|Đúng lúc ấy, Tuấn bước vào hang.",
            "@st:5",
            "@map:5:2:6",
            "@bg:0",
            "|Hang Yêu Vương. Mọi người đang bị thương nên không thể trợ giúp. Tuấn phải tự mình tiến sâu, đến Ải thứ tư."
        },
        // 6 - TƯỚNG 1
        {
            "|Ải thứ tư. Mọi người nằm la liệt, bị thương nặng. Các tướng lĩnh của Yêu Vương đứng chắn phía trước.",
            "GVCN|Tuấn?! Em đến thật sao... Nếu không thắng nổi thì mau chạy đi, bọn chúng quá mạnh!",
            "Tuấn|Lần này em sẽ không bỏ chạy nữa.",
            "Tướng Thiết Giáp|Ha ha! Tiểu tử, dám đến một mình à? Để ta nghiền nát ngươi!",
            "@battle:1:" + S_GEN2
        },
        // 7 - TƯỚNG 2
        {
            "@st:6",
            "@heal:50",
            "|Tuấn đã mạnh hơn trước rất nhiều. Tướng Thiết Giáp gục ngã, mọi người tràn trề hy vọng.",
            "Tướng Độc Nhện|Hừ, đừng đắc ý sớm! Đến lượt ta!",
            "@battle:2:" + S_GEN3
        },
        // 8 - TƯỚNG 3
        {
            "@st:7",
            "@heal:50",
            "|Tướng Độc Nhện bị hạ gục.",
            "Tướng Hỏa Long|Lũ vô dụng! Để ta thiêu rụi tiểu tử này!",
            "@battle:3:" + S_GEN4
        },
        // 9 - TƯỚNG 4
        {
            "@st:8",
            "@heal:50",
            "|Tướng Hỏa Long cũng không cản nổi Tuấn.",
            "Tướng Ảnh Ma|Ngươi mạnh đấy... nhưng bóng tối sẽ nuốt chửng ngươi!",
            "@battle:4:" + S_BOSS1
        },
        // 10 - YÊU VƯƠNG (dạng thường)
        {
            "@st:9",
            "@heal:50",
            "|Tuấn lần lượt đánh bại hết các tướng lĩnh. Mọi người vỗ tay hoan hô.",
            "|Giờ chỉ còn lại Yêu Vương. Hắn bước xuống từ ngai vàng, cười nhạt.",
            "Yêu Vương|Tự vác xác đến, tốt lắm. Đỡ cho ta phải đi tìm.",
            "Tuấn|Ta sẽ trả thù cho Hoa và những người đã ngã xuống!",
            "@battle:5:" + S_BOSS2
        },
        // 11 - YÊU VƯƠNG KHỔNG LỒ
        {
            "@st:10",
            "|Qua vài hiệp đấu, Tuấn đã nhỉnh hơn và có vẻ sắp chiến thắng.",
            "Yêu Vương|Khà khà khà... Ngươi tưởng đã thắng rồi sao?",
            "@flash",
            "@flash",
            "|Yêu Vương hóa thành hình dạng thật: một con quái vật khổng lồ! Khí tức của hắn áp đảo toàn bộ phe ta.",
            "Tuấn|Ta không sợ ngươi nữa!",
            "@battle:6:" + S_EPILOGUE
        },
        // 12 - KẾT THÚC TRẬN CHIẾN, TRỞ VỀ THẾ GIỚI CŨ
        {
            "|Hai bên đánh nhau một hồi long trời lở đất, và cuối cùng Tuấn đã đánh bại Yêu Vương.",
            "|Mọi người vỗ tay hoan hô. Tuấn quay lại nhìn mọi người, khẽ mỉm cười rồi ngất đi.",
            "@love:0",
            "@bg:1",
            "|...",
            "@st:11",
            "@map:0:7:6",
            "@bg:0",
            "|Tuấn tỉnh dậy, thấy mình vẫn đang đứng trên đường. Một chiếc xe tải lao thẳng đến!",
            "@flash",
            "|Tuấn lập tức nhảy vọt ra sau, tránh được chiếc xe.",
            "|Vừa hoàn hồn, cậu nhìn quanh. Quang cảnh thật quen thuộc... cậu đã quay về thế giới của mình!",
            "Tuấn|Quãng thời gian vừa rồi là thật hay mơ? Không biết ở thế giới kia mọi người sao rồi...",
            "|Đang mông lung thì từ đằng xa, Tuấn thấy Hoa đang đi một mình. Cậu vui đến chảy nước mắt. (Hãy đi về phía Hoa)"
        },
        // 13 - KẾT: BỌN BẮT NẠT QUAY LẠI
        {
            "|Bỗng đám bắt nạt lần trước chạy đến vây quanh Hoa. Hoa sợ hãi ngồi xuống, co rúm lại.",
            "Côn đồ|Hê hê, lần này không ai cứu mày đâu!",
            "Tuấn|Dừng lại! Tránh xa cô ấy ra!",
            "Côn đồ|À, lại thằng nhát cáy lúc sáng. Giờ thích làm anh hùng à? Để tao cho mày biết dám động đến bọn tao thì sẽ thế nào!",
            "@battle:7:" + S_END2
        },
        // 14 - KẾT: CẢNH CUỐI
        {
            "|Lần này theo phản xạ, Tuấn né được cú đấm, đá văng một tên rồi đánh cho cả bọn một trận tơi bời. Chúng sợ quá chạy hết.",
            "|Tuấn quay lại đỡ Hoa dậy.",
            "Tuấn|Hoa, cậu có sao không?",
            "Hoa|Mình không sao. Cảm ơn cậu... Thật không ngờ cậu lại giỏi như thế.",
            "Tuấn|Không có gì đâu. Tớ xin lỗi vì sáng nay đã không bảo vệ cậu.",
            "|Hoa mỉm cười, đưa tay khẽ lau vết máu trên má Tuấn.",
            "Hoa|Cậu đã làm rất tốt. Cậu là người mạnh mẽ nhất mà Hoa từng gặp.",
            "|Câu nói ấy... sao thật quen thuộc.",
            "|Hoa cười tươi và chạy về phía trước. Chợt nhận ra điều gì đó, Tuấn cũng mỉm cười và đuổi theo cô.",
            "@ending"
        },
        // 15 - SỨC MẠNH TÌNH YÊU (giữa trận Yêu Vương Khổng Lồ)
        {
            "|Tuấn lại gượng dậy lao vào, rồi lại bị đánh bay. Mọi thứ mờ dần trong mắt cậu. Lần này cậu nằm gục, không đứng dậy nữa.",
            "|Mọi người chạy đến ôm lấy Tuấn, khóc thương cho cậu.",
            "@bg:1",
            "|Không gian tinh thần hiện lên. Hoa xuất hiện, đẹp như một thiên thần.",
            "Hoa|Cậu đã làm rất tốt. Cậu là người mạnh mẽ nhất mà Hoa từng gặp.",
            "Hoa|Cậu đã dám hy sinh vì những người không thuộc về thế giới của cậu. Chỉ cần tập trung, hãy cảm nhận tình yêu thương của mọi người.",
            "|Hoa mỉm cười rồi biến mất.",
            "@bg:0",
            "|Tuấn mở mắt, thấy mọi người đang cầu nguyện cho mình. Cậu hít sâu, cảm nhận tình yêu của mọi người.",
            "|Một luồng khí tức vô cùng lớn chảy từ mọi người, tập trung vào Tuấn.",
            "@flash",
            "@flash",
            "|Tuấn đứng dậy, người tỏa khói, hai nắm đấm bừng cháy! [Sức Mạnh Tình Yêu: tấn công x2,5, phòng thủ x2, hồi sức mỗi lượt, kỹ năng mới]",
            "@love:1"
        },
        // 16.. - HỘI THOẠI NPC
        { "GVCN|Chào em. Hôm nay trường vẫn yên bình nhỉ. Nhưng em đừng đi xa khỏi sân trường nhé." },
        { "Bạn học|Tuấn ơi, tan học đi căng tin không? Nghe nói có đồ ăn mới đấy!" },
        { "GVCN|Cố gắng lên Tuấn. Để thầy giúp em hồi sức.", "@heal:100", "|Cả đội được hồi đầy HP và MP." },
        { "Hiệu trưởng|Mọi người đều tin em, Tuấn. Hãy cảm nhận sức mạnh bên trong mình." },
        { "Bạn học|Tụi mình sẽ hỗ trợ cậu trên chiến trường. Cứ yên tâm đánh quái nhé!" },
        { "Cảnh sát|Chúng tôi đang giữ trật tự quanh đây. Khi giao chiến, cứ gọi: tôi sẽ hú còi làm quái choáng!" },
        { "Đồng đội|Tuấn... cố lên... Hãy thắng hắn..." }
    };

    /** NPC: {bản đồ, x, y, loại, stMin, stMax, kịch bản (-1 = không nói chuyện)}
     *  loại: 0 Hoa, 1 GVCN, 2 Hiệu trưởng, 3 Bạn học, 4 Cảnh sát, 5 người bị thương, 6 côn đồ */
    public static final int[][] NPC = {
        {0, 12, 6, 0, 0, 0, -1},
        {0, 11, 5, 6, 0, 0, -1}, {0, 13, 5, 6, 0, 0, -1}, {0, 12, 7, 6, 0, 0, -1},
        {1, 11, 8, 0, 1, 1, S_SCHOOL},
        {1, 6, 7, 1, 1, 1, S_T_GVCN1},
        {1, 15, 10, 3, 1, 1, S_T_BAN1},
        {1, 6, 7, 1, 2, 4, S_T_GVCN2},
        {1, 13, 5, 2, 2, 4, S_T_HT},
        {1, 15, 10, 3, 2, 4, S_T_BAN2},
        {4, 3, 15, 4, 4, 4, S_T_CS},
        {5, 34, 3, 5, 5, 10, S_T_FALL}, {5, 34, 6, 5, 5, 10, S_T_FALL}, {5, 34, 9, 5, 5, 10, S_T_FALL},
        {0, 20, 6, 0, 11, 11, -1},
        {0, 19, 5, 6, 11, 11, -1}, {0, 21, 5, 6, 11, 11, -1}, {0, 20, 7, 6, 11, 11, -1}
    };

    /** Sự kiện khi bước vào vùng: {bản đồ, x1, y1, x2, y2, stMin, stMax, kịch bản}
     *  kịch bản đặc biệt: -1 chuỗi tướng/Yêu Vương theo st, -2 kiểm tra cấp Cổng Hang, -3 vào lại Hang */
    public static final int[][] EV = {
        {3, 14, 4, 15, 7, 3, 3, S_DIKE},
        {4, 30, 11, 31, 13, 4, 4, -2},
        {4, 30, 11, 31, 13, 5, 10, -3},
        {5, 38, 1, 39, 10, 5, 10, -1},
        {0, 13, 1, 14, 10, 11, 11, S_END1}
    };
}
