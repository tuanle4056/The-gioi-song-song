/**
 * Toàn bộ cốt truyện dạng dữ liệu.
 *
 * Mỗi kịch bản là một mảng chuỗi:
 *   "Tên|Lời thoại"    hội thoại (Tên để trống = lời dẫn)
 *   "@lệnh:tham số"    lệnh:
 *      flash                  chớp sáng
 *      img:n                  ảnh cảnh (0 tắt, xem Scenes.draw)
 *      bg:n                   0 hiện cảnh, 1 màn đen
 *      map:id:x:y             chuyển bản đồ
 *      st:n                   đặt giai đoạn truyện
 *      heal:phầnTrăm          hồi HP/MP cho tất cả nhân vật
 *      love:0/1               Sức Mạnh Tình Yêu
 *      team:a:b:c             chọn đội cho trận kế tiếp (0 Tuấn, 1 Hoa, 2 GVCN, 3 Hiệu trưởng, 4 Bạn học, 5 Cảnh sát)
 *      battle:idTrận:kịchBảnTiếp:chếĐộThua            trận cốt truyện (xem Monster.group)
 *      wave:cấp:sốQuái:kịchBảnTiếp:chếĐộThua          đợt 1-3 quái thường
 *         chế độ thua: 0 Game Over, 1 thua vẫn tiếp truyện (ép thua), 2 thua thì làm lại trận
 *      iflost:kịchBản         nếu trận vừa rồi thua thì nhảy sang kịch bản đó
 *      gold:n / potion:n      thưởng vàng / thuốc
 *      item:id                nhận trang bị vào túi đồ (1 Gậy gỗ, 2 Áo vải)
 *      autoequip:n            nhân vật n tự mang trang bị còn trong túi (đủ cấp)
 *      qdone:n                đánh dấu nhiệm vụ n hoàn thành
 *      ending                 kết thúc game
 *
 * Giai đoạn truyện (st):
 *  0 mở đầu | 1 sân trường | 2 làng quê (luyện tập, nhiệm vụ) | 3 con đê | 4 làng quê (luyện một mình đến cấp cao hơn)
 *  5-8 bốn tướng | 9 Yêu Vương | 10 Yêu Vương Khổng Lồ | 11 kết thúc ngoài đời
 */
public class Story {
    public static final int LAIR_LV = 45; // cấp tối thiểu của Tuấn để vào Hang

    public static final int S_PROLOGUE = 0, S_PRO2 = 1, S_PRO3 = 2, S_PRO4 = 3,
            S_SCHOOL = 4, S_SCH2 = 5, S_SCH3 = 6, S_SCH4 = 7,
            S_TRAIN4 = 8,
            S_ASSAULT = 9, S_AS2 = 10, S_AS3 = 11, S_AS4 = 12, S_AS5 = 13, S_AS6 = 14, S_AS7 = 15, S_AS8 = 16,
            S_DIKE = 17,
            S_GOLAIR = 18, S_G1B = 19, S_G2A = 20, S_G2B = 21, S_G3A = 22, S_G3B = 23, S_G4 = 24, S_G4C = 25,
            S_GEN1 = 26, S_GEN2 = 27, S_GEN3 = 28, S_GEN4 = 29, S_BOSS1 = 30, S_BOSS2 = 31,
            S_EPILOGUE = 32, S_END1 = 33, S_END2 = 34, S_LOVE = 35,
            S_T_GVCN1 = 36, S_T_BAN1 = 37, S_T_GVCN2 = 38, S_T_HT = 39, S_T_BAN2 = 40, S_T_CS = 41, S_T_FALL = 42,
            S_T_VILL = 43, S_HT_IDLE = 44;

    public static final String[][] S = {
        // 0 - MỞ ĐẦU: Hoa bị bắt nạt, Tuấn sợ hãi. Người chơi điều khiển Hoa.
        {
            "@img:1",
            "|Tuấn là nam sinh lớp 12 trầm lặng, có phần nhút nhát. Cậu thầm thích Hoa, bạn cùng lớp, đã lâu nhưng chưa bao giờ đủ can đảm thổ lộ.",
            "@img:2",
            "|Hôm nay, một nhóm thanh niên to khỏe chặn đường Hoa để trêu ghẹo, bắt nạt.",
            "Côn đồ|Em gái xinh quá! Đi chơi với tụi anh đi!",
            "Hoa|Tránh ra! Tôi không đi đâu hết!",
            "Tuấn|(Mình phải giúp cậu ấy... nhưng chân mình không nhúc nhích nổi...)",
            "|Tuấn đứng chết lặng. Hoa đành một mình chống cự. [Bạn điều khiển Hoa. Trong các trận không có Tuấn, không dùng được thuốc]",
            "@team:1",
            "@battle:8:" + S_PRO2 + ":1"
        },
        // 1 - sau trận 1
        {
            "|Hoa giằng được ít đồ từ bọn chúng. [Nhận: 10 vàng, 1 thuốc]",
            "@gold:10",
            "@potion:1",
            "@heal:25",
            "@iflost:" + S_PRO4,
            "Côn đồ|Con nhóc này cũng biết đánh à? Anh em, xông lên!",
            "@team:1",
            "@battle:9:" + S_PRO3 + ":1"
        },
        // 2 - sau trận 2
        {
            "|Hoa giằng được thêm một món đồ. [Nhận: 15 vàng, Thước kẻ]",
            "@gold:15",
            "@item:1",
            "@heal:25",
            "@iflost:" + S_PRO4,
            "@img:2",
            "Thủ lĩnh côn đồ|Được lắm, đủ rồi đấy. Để đại ca ra tay!",
            "|Tên thủ lĩnh to khỏe hơn hẳn bước ra cùng hai tên đàn em. Hoa đã kiệt sức nhưng vẫn không chịu lùi.",
            "@team:1",
            "@battle:10:" + S_PRO4 + ":1"
        },
        // 3 - sau trận 3 (ép thua): Hoa gục, xe tải, sang thế giới khác
        {
            "|Hoa gục xuống, nhưng trong lúc giằng co đã giật được chiếc túi của chúng. [Nhận: 20 vàng, Áo ba lỗ]",
            "@gold:20",
            "@item:12",
            "@img:3",
            "|Hoa bị dồn vào thế bị động đến bật khóc. May có người lớn đi ngang qua can thiệp, nhóm bắt nạt mới chịu bỏ đi.",
            "@img:4",
            "|Hoa quay sang nhìn Tuấn bằng ánh mắt thất vọng.",
            "@img:5",
            "|Tuấn lủi thủi đi về. Ánh mắt ấy ám ảnh, dằn vặt cậu đến mức quên cả nhìn đường.",
            "@heal:100",
            "@img:7",
            "|Một chiếc xe tải lao thẳng tới trước mặt!",
            "@img:0",
            "@bg:1",
            "|Trời tối sầm lại...",
            "@map:1:10:10",
            "@st:1",
            "@bg:0",
            "|Khi mở mắt, Tuấn thấy mình đang ở sân trường cùng bạn bè, bình yên như mọi ngày.",
            "|Mang theo sự áy náy, Tuấn muốn tìm Hoa để xin lỗi. (Hãy nói chuyện với Hoa)"
        },
        // 4 - SÂN TRƯỜNG: quái tấn công. Cặp 1: Hoa + Bạn học.
        {
            "Tuấn|Hoa, tớ xin lỗi... hôm trước tớ đã không dám bảo vệ cậu.",
            "Hoa|Hôm trước ư? Làm gì có chuyện đó. Cậu xin lỗi chuyện gì vậy?",
            "Tuấn|(Sao lại thế này...?)",
            "@flash",
            "@img:8",
            "|Bất ngờ, yêu ma quỷ quái từ đâu tràn vào sân trường, săn đuổi và bắt cóc học sinh để đem đi hiến tế.",
            "Tuấn|Chuyện gì đang xảy ra vậy?!",
            "Hoa|Thế giới này vốn có những thứ như vậy. Theo lời tiên tri, sẽ có một người đủ mạnh xuất hiện ở đây để chấm dứt tất cả.",
            "Hoa|Vì thế quái vật liên tục tấn công trường và các vùng lân cận để truy tìm tung tích người đó, dù chưa ai biết người đó là ai cả.",
            "GVCN|Sao em lại không biết? Ở đây ai cũng biết điều đó mà.",
            "Tuấn|Em... đầu óc em đang rối lắm. Mọi thứ khác hẳn thế giới của em.",
            "|Hoa khẽ mỉm cười, còn GVCN thì nhìn cậu đầy nghi hoặc.",
            "|Các thầy cô lập tức xông lên chống trả, dựng lá chắn bảo vệ học trò. Tuấn lạc lõng nép phía sau. Mọi người chia thành từng cặp giữ mặt trận.",
            "Hoa|Bạn học, ra sân sau với tớ! [Bạn điều khiển Hoa và Bạn học]",
            "@team:1:4",
            "@wave:0:2:" + S_SCH2 + ":1"
        },
        // 5 - cặp 2: GVCN + Hiệu trưởng
        {
            "@img:8",
            "|Hoa và Bạn học đẩy lùi làn sóng đầu tiên. [Nhận: 15 vàng, 1 thuốc]",
            "@gold:15",
            "@potion:1",
            "@iflost:" + S_SCH4,
            "GVCN|Hiệu trưởng, cánh bên này giao cho chúng ta! [Bạn điều khiển GVCN và Hiệu trưởng]",
            "@team:2:3",
            "@wave:0:3:" + S_SCH3 + ":1"
        },
        // 6 - cặp 3: Cảnh sát + Hoa (bầy quái, ép thua)
        {
            "@img:8",
            "|Hai thầy cô giữ vững cánh trái. [Nhận: 20 vàng, 1 thuốc]",
            "@gold:20",
            "@potion:1",
            "@iflost:" + S_SCH4,
            "|Do quái vật nhiều lần tấn công với quy mô ngày càng lớn, lực lượng bên ta tổn thất và suy yếu rõ rệt. Một bầy quái khổng lồ tràn vào cổng trường!",
            "Cảnh sát|Hoa, cô lùi lại! Tôi và cô chặn cổng! [Bạn điều khiển Cảnh sát và Hoa]",
            "@team:5:1",
            "@battle:13:" + S_SCH4 + ":1"
        },
        // 7 - TUẤN BỘC PHÁT, được GVCN nhận huấn luyện, chuyển về làng quê
        {
            "@img:8",
            "|Hoa và Cảnh sát gục xuống, kiệt sức. Cả sân trường tan hoang.",
            "@heal:100",
            "@img:9",
            "|Đúng lúc căng thẳng nhất, một con quái vật lao thẳng về phía Hoa và Tuấn.",
            "Tuấn|Aaaa!",
            "@flash",
            "@img:10",
            "|Tuấn co rúm, theo phản xạ giơ tay ra đỡ. Một luồng sức mạnh bùng ra, quét sạch một phần tư quân số quái vật!",
            "|Mọi người sững sờ, rồi nhanh chóng chớp thời cơ tiến lên đánh lui bầy quái.",
            "@bg:1",
            "@img:11",
            "|Sau đó, Hoa, GVCN và thầy Hiệu trưởng gặp riêng Tuấn để hỏi về lai lịch.",
            "Tuấn|Em thật sự không biết chuyện gì cả. Em không phải người trong lời tiên tri... và em sợ lắm.",
            "Hiệu trưởng|Em chính là người mạnh nhất, là hy vọng của nhân loại. Hãy thử dùng sức mạnh xem.",
            "|Tuấn thử theo lời mọi người... nhưng không có chút năng lực nào.",
            "GVCN|Dù vậy, chúng tôi vẫn tin chắc đó là em. Hãy để chúng tôi huấn luyện em.",
            "Hiệu trưởng|Bọn quỷ đã thấy sức mạnh của em. Lần sau chúng sẽ đánh mạnh hơn, đông hơn để tiêu diệt em.",
            "|Tuấn miễn cưỡng đồng ý. Cậu chỉ muốn về thế giới cũ, nhiều lần muốn bỏ cuộc, nhưng Hoa luôn ở bên động viên, giúp đỡ.",
            "GVCN|Chúng ta sẽ đưa em về làng quê yên tĩnh phía sau trường để rèn luyện. Trưởng thôn ở đó sẽ giao việc cho em.",
            "@autoequip:0",
            "@st:2",
            "@img:0",
            "@map:6:28:12",
            "@bg:0",
            "|Làng quê: nơi Tuấn rèn luyện. Có nhà để nghỉ, cửa hàng, Thợ rèn và Trưởng thôn; 15 cổng dẫn tới các vùng khác. [Bấm Menu để mở Túi đồ, Nhiệm vụ, Map]",
            "Trưởng thôn|Cháu là Tuấn phải không? Ta đã nghe về cháu. Hãy nói chuyện với ta để nhận việc đầu tiên."
        },
        // 8 - (không dùng, giữ chỗ)
        { "|..." },
        // 9 - TỔNG TẤN CÔNG: cặp Hiệu trưởng + GVCN (trận 1)
        {
            "@qdone:15",
            "Hiệu trưởng|Tốt lắm, Tuấn. Thầy rất mừng khi thấy em tiến bộ như vậy...",
            "@img:12",
            "|Bỗng tiếng chuông báo động vang lên khắp sân trường. Bọn quái tổng tấn công!",
            "|Tất cả mọi người cùng chống trả. Mỗi cặp giữ một mũi trận.",
            "GVCN|Hiệu trưởng, chúng ta giữ cánh trái! [Bạn điều khiển GVCN và Hiệu trưởng]",
            "@team:3:2",
            "@wave:0:2:" + S_AS2 + ":2"
        },
        // 10 - Hiệu trưởng + GVCN (trận 2)
        {
            "@heal:25",
            "@img:12",
            "|Đợt quái thứ hai ập đến cánh trái.",
            "@team:3:2",
            "@wave:0:3:" + S_AS3 + ":2"
        },
        // 11 - Tuấn + Hoa (trận 1)
        {
            "@heal:25",
            "@img:12",
            "|Cánh giữa, Tuấn và Hoa cùng chống trả.",
            "Hoa|Tuấn, cậu ở bên tớ nhé! [Bạn điều khiển Tuấn và Hoa]",
            "@team:0:1",
            "@wave:0:2:" + S_AS4 + ":2"
        },
        // 12 - Tuấn + Hoa (trận 2)
        {
            "@heal:25",
            "@img:12",
            "|Quái vật vẫn tiếp tục kéo đến.",
            "@team:0:1",
            "@wave:0:3:" + S_AS5 + ":2"
        },
        // 13 - Bạn học + Cảnh sát (trận 1)
        {
            "@heal:25",
            "@img:12",
            "|Ở cánh phải, Bạn học và Cảnh sát đang chống đỡ. [Bạn điều khiển Bạn học và Cảnh sát]",
            "@team:4:5",
            "@wave:0:2:" + S_AS6 + ":2"
        },
        // 14 - Bạn học + Cảnh sát (trận 2)
        {
            "@heal:25",
            "@img:12",
            "|Cánh phải bị dồn ép, nhưng họ vẫn giữ được.",
            "@team:4:5",
            "@wave:0:3:" + S_AS7 + ":2"
        },
        // 15 - YÊU VƯƠNG xuất hiện, bốn người cùng đánh nhưng thua
        {
            "@heal:30",
            "@img:13",
            "|Đúng lúc ấy, mặt đất rung chuyển. Yêu Vương xuất hiện!",
            "Yêu Vương|Hahaha! Người trong lời tiên tri đâu? Ra đây cho ta xem mặt!",
            "GVCN|Hiệu trưởng, Hoa, Cảnh sát, cùng xông lên chặn hắn lại! [Bạn điều khiển GVCN, Hiệu trưởng, Hoa, Cảnh sát]",
            "@team:3:2:1:5",
            "@battle:19:" + S_AS8 + ":1"
        },
        // 16 - Yêu Vương áp đảo, Tuấn bỏ chạy
        {
            "@img:16",
            "|Sức mạnh của Yêu Vương quá vượt trội. Mọi người chùn bước, tổn thất nặng nề.",
            "@heal:100",
            "@img:14",
            "|Mọi người ngoái nhìn Tuấn với tia hy vọng cuối cùng.",
            "Tuấn|(Chân mình... không nhấc nổi... Mình sợ quá...)",
            "@img:15",
            "|Tuấn quay lưng bỏ chạy.",
            "@img:0",
            "@map:6:28:12",
            "@bg:0",
            "|Mọi người kịp rút lui, nhưng không còn đặt hy vọng vào Tuấn nữa.",
            "GVCN|Chúng ta sẽ chuẩn bị lực lượng trong một tháng, rồi dồn tổng lực đánh vào sào huyệt Yêu Vương. Tuấn, em đi cùng hay không tùy em.",
            "Tuấn|...",
            "@img:0",
            "|Mọi người chia nhau đi tập hợp nhân lực. Tuấn lủi thủi đi về một mình trên con đê.",
            "@leave",
            "@st:3",
            "@map:3:2:5",
            "@bg:0",
            "|(Hãy đi dọc con đê về phía đông.)"
        },
        // 17 - CON ĐÊ: Hoa hy sinh, đám tang, quyết tâm
        {
            "@img:17",
            "|Hoa chạy đuổi theo Tuấn trên con đê.",
            "Hoa|Tuấn! Đợi đã! Đừng nản lòng, ai cũng sợ cả. Quan trọng là...",
            "@img:18",
            "|Hoa đỡ đòn chí mạng cho Tuấn rồi hy sinh. Tuấn chỉ biết ôm lấy Hoa rồi khóc.",
            "@bg:1",
            "@img:19",
            "|Ngày hôm sau, tại đám tang của Hoa, GVCN, các bạn học và mọi người đến viếng thăm.",
            "|Tuấn đứng sau cùng, lặng lẽ khóc, răng nghiến chặt, tay nắm chặt, rồi quay đi.",
            "Tuấn|Mình sẽ đánh bại Yêu Vương. Vì Hoa... vì tất cả những người đã ngã xuống.",
            "@img:0",
            "|Từ hôm đó, Tuấn miệt mài luyện tập, bất kể ngày đêm, mưa nắng sương gió.",
                        "@st:4",
            "@map:6:28:12",
            "@bg:0",
            "|Tuấn trở về làng quê. Hoa đã không còn... Cậu siết chặt nắm tay.",
            "|Hãy gặp Trưởng thôn, tiếp tục rèn luyện đến cấp cao hơn rồi vào Cổng Hang (cổng cuối cùng trong làng)."
        },
        // 18 - VÀO HANG, ải 1: cặp GVCN + Hiệu trưởng
        {
            "|Một tháng sau, mọi người tập hợp đông đủ, nhưng vắng Tuấn.",
            "|Nghĩ rằng Tuấn sẽ không đến, họ bắt đầu cuộc tổng tấn công vào hang động sào huyệt Yêu Vương. Mỗi ải chia hai cặp.",
            "GVCN|Ải thứ nhất! Hiệu trưởng, mình đi mũi bên trái! [Bạn điều khiển GVCN và Hiệu trưởng]",
            "@team:3:2",
            "@wave:0:2:" + S_G1B + ":2"
        },
        // 19 - ải 1: cặp Bạn học + Cảnh sát
        {
            "@heal:25",
            "Bạn học|Anh cảnh sát, mình đánh mũi bên phải! [Bạn điều khiển Bạn học và Cảnh sát]",
            "@team:4:5",
            "@wave:0:3:" + S_G2A + ":2"
        },
        // 20 - ải 2: GVCN + Hiệu trưởng
        {
            "|Ải thứ nhất bị phá. [Nhận: 20 vàng]",
            "@gold:20",
            "@heal:25",
            "Hiệu trưởng|Đừng chủ quan! Tiến lên, ải thứ hai!",
            "@team:3:2",
            "@wave:0:2:" + S_G2B + ":2"
        },
        // 21 - ải 2: Bạn học + Cảnh sát
        {
            "@heal:25",
            "@team:4:5",
            "@wave:0:3:" + S_G3A + ":2"
        },
        // 22 - ải 3: GVCN + Hiệu trưởng
        {
            "|Ải thứ hai thất thủ. [Nhận: 25 vàng]",
            "@gold:25",
            "@heal:25",
            "Bạn học|Sắp đến ải thứ ba rồi, cố lên mọi người!",
            "@team:3:2",
            "@wave:0:2:" + S_G3B + ":2"
        },
        // 23 - ải 3: Bạn học + Cảnh sát
        {
            "@heal:25",
            "@team:4:5",
            "@wave:0:3:" + S_G4 + ":2"
        },
        // 24 - ải 4: Tướng Thiết Giáp, cả bốn người cùng đánh nhưng thua
        {
            "|Ải thứ ba thất thủ. Qua ba ải đầu, mọi người vượt qua khá dễ dàng. [Nhận: 30 vàng]",
            "@gold:30",
            "@heal:35",
            "|Nhưng đến ải thứ tư, tướng lĩnh của Yêu Vương xuất hiện.",
            "Tướng Thiết Giáp|Lũ kiến hôi, dám xông vào đây! Chết đi!",
            "GVCN|Cả bốn người cùng lên! [Bạn điều khiển GVCN, Hiệu trưởng, Bạn học, Cảnh sát]",
            "@team:2:3:4:5",
            "@battle:17:" + S_G4C + ":1"
        },
        // 25 - cả đội thất bại, Tuấn xuất hiện
        {
            "|Tướng Thiết Giáp quá mạnh, đánh bại hết mọi người phe ta.",
            "Yêu Vương|Hahaha! Giao thằng nhóc đó ra đây thì ta tha cho các ngươi!",
            "GVCN|Không bao giờ! Chúng tôi quyết chiến đến cùng!",
            "|Nhưng không ai còn đủ sức đứng dậy. Mọi người đều hết hy vọng.",
            "|Đúng lúc ấy, Tuấn bước vào hang.",
            "@heal:100",
            "@st:5",
            "@map:5:2:6",
            "@bg:0",
            "|Hang Yêu Vương. Mọi người đang bị thương nặng. Tuấn phải tự mình tiến sâu, đến Ải thứ tư."
        },
        // 26 - TƯỚNG 1 (Tuấn một mình)
        {
            "|Ải thứ tư. Mọi người nằm la liệt, bị thương nặng. Các tướng lĩnh của Yêu Vương đứng chắn phía trước.",
            "GVCN|Tuấn?! Em đến thật sao... Nếu không thắng nổi thì mau chạy đi, bọn chúng quá mạnh!",
            "Tuấn|Lần này em sẽ không bỏ chạy nữa.",
            "Tướng Thiết Giáp|Ha ha! Tiểu tử, dám đến một mình à? Để ta nghiền nát ngươi!",
            "@battle:1:" + S_GEN2 + ":0"
        },
        // 27 - TƯỚNG 2
        {
            "@st:6",
            "@heal:50",
            "|Tuấn đã mạnh hơn trước rất nhiều. Tướng Thiết Giáp gục ngã, mọi người tràn trề hy vọng.",
            "Tướng Độc Xà|Hừ, đừng đắc ý sớm! Đến lượt ta!",
            "@battle:2:" + S_GEN3 + ":0"
        },
        // 28 - TƯỚNG 3
        {
            "@st:7",
            "@heal:50",
            "|Tướng Độc Xà bị hạ gục.",
            "Tướng Hỏa Long|Lũ vô dụng! Để ta thiêu rụi tiểu tử này!",
            "@battle:3:" + S_GEN4 + ":0"
        },
        // 29 - TƯỚNG 4
        {
            "@st:8",
            "@heal:50",
            "|Tướng Hỏa Long cũng không cản nổi Tuấn.",
            "Tướng Ảnh Ma|Ngươi mạnh đấy... nhưng bóng tối sẽ nuốt chửng ngươi!",
            "@battle:4:" + S_BOSS1 + ":0"
        },
        // 30 - YÊU VƯƠNG (dạng thường)
        {
            "@st:9",
            "@heal:50",
            "|Tuấn lần lượt đánh bại hết các tướng lĩnh. Mọi người vỗ tay hoan hô.",
            "|Giờ chỉ còn lại Yêu Vương. Hắn bước xuống từ ngai vàng, cười nhạt.",
            "Yêu Vương|Tự vác xác đến, tốt lắm. Đỡ cho ta phải đi tìm.",
            "Tuấn|Ta sẽ trả thù cho Hoa và những người đã ngã xuống!",
            "@battle:5:" + S_BOSS2 + ":0"
        },
        // 31 - YÊU VƯƠNG KHỔNG LỒ
        {
            "@st:10",
            "|Qua vài hiệp đấu, Tuấn đã nhỉnh hơn và có vẻ sắp chiến thắng.",
            "Yêu Vương|Khà khà khà... Ngươi tưởng đã thắng rồi sao?",
            "@flash",
            "@flash",
            "@form",
            "|Yêu Vương hóa thành hình dạng thật: một con quái vật khổng lồ! Khí tức của hắn áp đảo toàn bộ phe ta.",
            "Tuấn|Ta sẽ đánh ngươi đến hơi thở cuối cùng!",
            "@battle:6:" + S_EPILOGUE + ":0"
        },
        // 32 - KẾT THÚC TRẬN CHIẾN, TRỞ VỀ THẾ GIỚI CŨ
        {
            "@img:25",
            "|Hai bên đánh nhau một hồi long trời lở đất, và cuối cùng Tuấn đã đánh bại Yêu Vương.",
            "|Mọi người vỗ tay hoan hô. Tuấn quay lại nhìn mọi người, khẽ mỉm cười rồi ngất đi.",
            "@love:0",
            "@img:0",
            "@bg:1",
            "|...",
            "@st:11",
            "@map:0:7:6",
            "@bg:0",
            "@img:22",
            "|Tuấn tỉnh dậy, thấy mình vẫn đang đứng trên đường. Một chiếc xe tải lao thẳng đến!",
            "@img:26",
            "|Tuấn lập tức nhảy vọt ra sau, tránh được chiếc xe.",
            "@img:0",
            "|Vừa hoàn hồn, cậu nhìn quanh. Quang cảnh thật quen thuộc... cậu đã quay về thế giới của mình!",
            "Tuấn|Quãng thời gian vừa rồi là thật hay mơ? Không biết ở thế giới kia mọi người sao rồi...",
            "|Đang mông lung thì từ đằng xa, Tuấn thấy Hoa đang đi một mình. Cậu vui đến chảy nước mắt. (Hãy đi về phía Hoa)"
        },
        // 33 - KẾT: BỌN BẮT NẠT QUAY LẠI
        {
            "|Bỗng đám bắt nạt lần trước chạy đến vây quanh Hoa. Hoa sợ hãi ngồi xuống, co rúm lại.",
            "Côn đồ|Hê hê, lần này không ai cứu mày đâu!",
            "Tuấn|Dừng lại! Tránh xa cô ấy ra!",
            "Côn đồ|À, lại thằng nhát cáy lúc sáng. Giờ thích làm anh hùng à? Để tao cho mày biết dám động đến bọn tao thì sẽ thế nào!",
            "@battle:7:" + S_END2 + ":0"
        },
        // 34 - KẾT: CẢNH CUỐI
        {
            "@img:23",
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
        // 35 - SỨC MẠNH TÌNH YÊU (giữa trận Yêu Vương Khổng Lồ)
        {
            "|Tuấn lại gượng dậy lao vào, rồi lại bị đánh bay. Mọi thứ mờ dần trong mắt cậu. Lần này cậu nằm gục, không đứng dậy nữa.",
            "|Mọi người chạy đến ôm lấy Tuấn, khóc thương cho cậu.",
            "@bg:1",
            "@img:20",
            "|Không gian tinh thần hiện lên. Hoa xuất hiện, đẹp như một thiên thần.",
            "Hoa|Cậu đã làm rất tốt. Cậu là người mạnh mẽ nhất mà Hoa từng gặp.",
            "Hoa|Cậu đã dám hy sinh vì những người không thuộc về thế giới của cậu. Chỉ cần tập trung, hãy cảm nhận tình yêu thương của mọi người.",
            "@img:21",
            "|Hoa mỉm cười rồi biến mất.",
            "@bg:0",
            "@img:24",
            "|Tuấn mở mắt, thấy mọi người đang cầu nguyện cho mình. Cậu hít sâu, cảm nhận tình yêu của mọi người.",
            "|Một luồng khí tức vô cùng lớn chảy từ mọi người, tập trung vào Tuấn.",
            "@flash",
            "@flash",
            "|Tuấn đứng dậy, người tỏa khói, hai nắm đấm bừng cháy! [Sức mạnh bùng cháy: ATK x1,4, DEF x1,25, hồi 4% HP mỗi lượt, tốn ít MP hơn]",
            "@img:0",
            "@love:1"
        },
        // 36.. - HỘI THOẠI NPC
        { "GVCN|Chào em. Hôm nay trường vẫn yên bình nhỉ. Nhưng em đừng đi xa khỏi sân trường nhé." },
        { "Bạn học|Tuấn ơi, tan học đi căng tin không? Nghe nói có đồ ăn mới đấy!" },
        { "GVCN|Cố gắng lên Tuấn. Để thầy giúp em hồi sức.", "@heal:100", "|Cả đội được hồi đầy HP và MP." },
        { "Hiệu trưởng|Mọi người đều tin em, Tuấn. Hãy cảm nhận sức mạnh bên trong mình." },
        { "Bạn học|Cậu cứ rèn luyện đi, tụi mình tin cậu. Muốn đánh cùng thì nhận nhiệm vụ ở làng nhé!" },
        { "Cảnh sát|Chúng tôi đang giữ trật tự quanh đây. Cứ yên tâm rèn luyện." },
        { "Đồng đội|Tuấn... cố lên... Hãy thắng hắn..." },
        { "Dân làng|Làng ta yên bình nhờ có cậu và Trưởng thôn. Cậu cứ nghỉ ngơi ở nhà khi mệt nhé." },
        { "Hiệu trưởng|Đừng nản nhé Tuấn. Mỗi trận đấu đều làm em mạnh hơn.", "Hiệu trưởng|Cứ bình tĩnh rèn luyện, thầy luôn tin em." }
    };

    /** NPC: {bản đồ, x, y, loại, stMin, stMax, kịch bản}
     *  kịch bản: >= 0 là số kịch bản, -1 không nói chuyện, -100-g mở menu nhiệm vụ của người giao g (xem Quests.G_*),
     *  -200 Hiệu trưởng ở trường (báo cáo / mở truyện tổng tấn công)
     *  loại: 0 Hoa, 1 GVCN, 2 Hiệu trưởng, 3 Bạn học, 4 Cảnh sát, 5 người bị thương, 6 côn đồ, 7 Trưởng thôn, 8 Thợ rèn, 9 Y tá, 10 Dân làng */
    public static final int[][] NPC = {
        {0, 12, 6, 0, 0, 0, -1},
        {0, 11, 5, 6, 0, 0, -1}, {0, 13, 5, 6, 0, 0, -1}, {0, 12, 7, 6, 0, 0, -1},
        {1, 11, 8, 0, 1, 1, S_SCHOOL},
        {1, 6, 7, 1, 1, 1, S_T_GVCN1},
        {1, 15, 10, 3, 1, 1, S_T_BAN1},
        {1, 6, 7, 1, 2, 4, S_T_GVCN2},
        {1, 13, 5, 2, 2, 10, -200},
        {1, 15, 10, 3, 2, 4, S_T_BAN2},
        // làng quê: người giao nhiệm vụ
        {6, 24, 8, 7, 2, 99, -107},
        {6, 18, 8, 8, 2, 99, -108},
        {6, 8, 14, 0, 2, 2, -100},
        {6, 12, 14, 1, 2, 4, -101},
        {6, 16, 14, 2, 2, 4, -102},
        {6, 20, 14, 3, 2, 4, -103},
        {6, 24, 14, 4, 2, 4, -104},
        {6, 28, 18, 9, 2, 99, -105},
        {6, 32, 14, 10, 2, 99, -106},
        {6, 36, 18, 10, 2, 99, S_T_VILL},
        {5, 34, 3, 5, 5, 10, S_T_FALL}, {5, 34, 6, 5, 5, 10, S_T_FALL}, {5, 34, 9, 5, 5, 10, S_T_FALL},
        {0, 20, 6, 0, 11, 11, -1},
        {0, 19, 5, 6, 11, 11, -1}, {0, 21, 5, 6, 11, 11, -1}, {0, 20, 7, 6, 11, 11, -1}
    };

    /** Sự kiện khi bước vào vùng: {bản đồ, x1, y1, x2, y2, stMin, stMax, kịch bản}
     *  kịch bản đặc biệt: -1 chuỗi tướng/Yêu Vương theo st */
    public static final int[][] EV = {
        {3, 14, 4, 15, 7, 3, 3, S_DIKE},
        {5, 38, 1, 39, 10, 5, 10, -1},
        {0, 13, 1, 14, 10, 11, 11, S_END1}
    };
}
