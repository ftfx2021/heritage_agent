/*
 Navicat Premium Data Transfer

 Source Server         : mysql
 Source Server Type    : MySQL
 Source Server Version : 80043 (8.0.43)
 Source Host           : localhost:3306
 Source Schema         : heritage_db

 Target Server Type    : MySQL
 Target Server Version : 80043 (8.0.43)
 File Encoding         : 65001

 Date: 28/11/2025 16:48:44
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for activity
-- ----------------------------
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动ID(支持数字ID和UUID)',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '展演/展览/培训/比赛',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地点',
  `description` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '描述',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0草稿 1报名中 2进行中 3已结束',
  `cover_file_id` bigint NULL DEFAULT NULL COMMENT '封面文件ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status_start`(`status` ASC, `start_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of activity
-- ----------------------------
INSERT INTO `activity` VALUES ('ACT-2025-001', '苏绣艺术体验课', '培训', '2025-11-01 09:00:00', '2025-11-01 12:00:00', '江苏省苏州市姑苏区苏绣艺术馆', '', 1, 90, '2025-10-10 10:00:00', '2025-10-10 10:00:00');
INSERT INTO `activity` VALUES ('ACT-2025-002', '中国传统手工艺精品展', '展览', '2025-10-15 08:00:00', '2025-10-25 18:00:00', '浙江省杭州市西湖区西湖文化广场', '', 2, 91, '2025-09-20 14:30:00', '2025-10-14 09:00:00');
INSERT INTO `activity` VALUES ('ACT-2025-003', '华县皮影戏专场演出', '展演', '2025-09-10 19:00:00', '2025-09-10 21:00:00', '陕西省西安市雁塔区陕西大剧院', '', 3, 92, '2025-08-25 10:00:00', '2025-09-11 08:00:00');
INSERT INTO `activity` VALUES ('ACT-2025-004', '潍坊传统风筝制作技艺大赛', '比赛', '2025-12-05 08:00:00', '2025-12-05 17:00:00', '山东省潍坊市奎文区潍坊世界风筝博物馆', '', 1, 89, '2025-10-12 15:00:00', '2025-10-12 15:00:00');
INSERT INTO `activity` VALUES ('ACT-2025-005', '蜀绣传承与创新技艺交流会', '培训', '2025-11-15 13:00:00', '2025-11-15 17:30:00', '四川省成都市锦江区蜀绣博物馆', '', 1, 88, '2025-10-13 09:30:00', '2025-10-13 09:30:00');
INSERT INTO `activity` VALUES ('ACT-2025-006', '景德镇青花瓷制作体验活动', '培训', '2025-11-20 09:00:00', '2025-11-22 18:00:00', '江西省景德镇市珠山区陶瓷文化创意园', '', 1, 111, '2025-10-14 11:00:00', '2025-10-14 11:00:00');

-- ----------------------------
-- Table structure for activity_signup
-- ----------------------------
DROP TABLE IF EXISTS `activity_signup`;
CREATE TABLE `activity_signup`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '活动ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2拒绝 3已签到',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_user`(`activity_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '活动报名' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of activity_signup
-- ----------------------------
INSERT INTO `activity_signup` VALUES (1, 'ACT-2025-001', 2, 1, '2025-10-11 10:30:00');
INSERT INTO `activity_signup` VALUES (2, 'ACT-2025-001', 4, 0, '2025-10-12 14:20:00');
INSERT INTO `activity_signup` VALUES (3, 'ACT-2025-005', 2, 3, '2025-10-13 15:45:00');
INSERT INTO `activity_signup` VALUES (4, 'ACT-2025-006', 4, 1, '2025-10-14 12:00:00');
INSERT INTO `activity_signup` VALUES (5, 'ACT-2025-006', 1, 1, '2025-10-15 09:59:43');
INSERT INTO `activity_signup` VALUES (6, 'ACT-2025-005', 1, 0, '2025-10-18 12:40:23');

-- ----------------------------
-- Table structure for course
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程ID(支持数字ID和UUID)',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `level` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '难度等级',
  `description` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '描述',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态',
  `cover_file_id` bigint NULL DEFAULT NULL COMMENT '封面文件ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课程' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of course
-- ----------------------------
INSERT INTO `course` VALUES ('CRS-2025-001', '苏绣基础技法入门课程', 'beginner', '本课程由国家级传承人张明德大师亲自授课，系统讲解苏绣的历史渊源、基本针法、配色原理等知识。通过理论讲解和实践操作相结合，帮助零基础学员快速入门。课程包含10个章节，每章节配有高清视频和图文教程，学完可独立完成简单的苏绣作品。', 1, NULL, '2025-09-01 10:00:00', '2025-09-01 10:00:00');
INSERT INTO `course` VALUES ('CRS-2025-002', '陕西华县皮影戏表演技艺', 'intermediate', '王建国老师主讲的皮影戏表演艺术课程，涵盖皮影雕刻、着色、操纵表演等全流程技艺。适合有一定戏曲基础的学员，课程深入讲解皮影人物造型设计、操纵技巧、配乐节奏等专业知识。配套视频演示经典剧目片段，学员可学习完整的皮影戏表演体系。', 1, NULL, '2025-09-10 14:00:00', '2025-09-10 14:00:00');
INSERT INTO `course` VALUES ('CRS-2025-003', '蜀绣进阶技法与创作实践', 'advanced', '陈玉梅老师的高级课程，专注于蜀绣的高级技法和创作设计。内容包括晕针、铺针、掺针等复杂针法，以及如何将传统技艺与现代审美结合。课程要求学员已掌握基础针法，通过学习可独立设计和创作蜀绣艺术品。提供大量经典作品案例分析。', 1, NULL, '2025-09-15 16:30:00', '2025-09-15 16:30:00');
INSERT INTO `course` VALUES ('CRS-2025-004', '潍坊传统风筝制作技艺全解', 'beginner', '刘德华大师的风筝制作课程，从选材、扎架、糊面、绘画到放飞，全流程讲解潍坊传统风筝的制作技艺。课程特色是龙头蜈蚣风筝的制作演示，详细讲解每个环节的要点和技巧。适合零基础学员，学完可制作中小型传统风筝。', 0, NULL, '2025-10-12 11:00:00', '2025-10-12 11:00:00');
INSERT INTO `course` VALUES ('CRS-2025-005', '西湖绸伞传统制作工艺', 'intermediate', '李秀英老师讲授西湖绸伞的传统制作技艺，包括竹骨制作、绸面张糊、彩绘装饰等工艺流程。课程强调手工技艺的精细度和传统工艺的传承，适合有手工基础的学员。学习后可掌握完整的绸伞制作技艺，了解杭州传统工艺文化。', 1, NULL, '2025-09-20 10:30:00', '2025-09-20 10:30:00');
INSERT INTO `course` VALUES ('CRS-2025-006', '景德镇青花瓷绘画技法精讲', 'intermediate', '景德镇资深陶艺师授课，专门讲解青花瓷的绘画技法。内容包括青花料的调配、毛笔运用技巧、传统纹饰绘制方法等。通过大量实例演示，帮助学员掌握青花瓷绘画的核心技艺。适合有绘画基础或陶艺基础的学员深入学习。', 1, NULL, '2025-09-25 15:00:00', '2025-09-25 15:00:00');

-- ----------------------------
-- Table structure for course_chapter
-- ----------------------------
DROP TABLE IF EXISTS `course_chapter`;
CREATE TABLE `course_chapter`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '章节标题',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '内容',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_course_sort`(`course_id` ASC, `sort` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '课程章节' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of course_chapter
-- ----------------------------
INSERT INTO `course_chapter` VALUES (1, 'CRS-2025-001', '第一章：苏绣的历史与文化', '介绍苏绣的起源、发展历程和文化内涵，了解苏绣在中国刺绣艺术中的地位。', 1);
INSERT INTO `course_chapter` VALUES (2, 'CRS-2025-001', '第二章：工具材料准备', '详细讲解苏绣所需的绣花针、绣线、绣架、绣布等材料的选择和使用方法。', 2);
INSERT INTO `course_chapter` VALUES (3, 'CRS-2025-001', '第三章：基础针法-平针', '学习苏绣最基本的平针技法，掌握针脚均匀、线条流畅的要领。', 3);
INSERT INTO `course_chapter` VALUES (4, 'CRS-2025-001', '第四章：基础针法-齐针', '学习齐针技法，了解如何让针脚整齐排列，形成平整的绣面。', 4);
INSERT INTO `course_chapter` VALUES (5, 'CRS-2025-001', '第五章：色彩搭配原理', '讲解苏绣的配色技巧，学习如何选择和搭配绣线颜色。', 5);
INSERT INTO `course_chapter` VALUES (6, 'CRS-2025-001', '第六章：简单图案绘制', '学习在绣布上绘制简单的花卉图案，为刺绣做准备。', 6);
INSERT INTO `course_chapter` VALUES (7, 'CRS-2025-001', '第七章：小型花卉刺绣实践', '通过实际操作，完成一朵简单的花卉刺绣作品。', 7);
INSERT INTO `course_chapter` VALUES (8, 'CRS-2025-001', '第八章：作品装裱技巧', '学习如何装裱和保存刺绣作品，让作品更加精美。', 8);
INSERT INTO `course_chapter` VALUES (9, 'CRS-2025-002', '第一章：皮影戏艺术概述', '介绍皮影戏的历史、流派和艺术特色，重点讲解华县皮影的独特之处。', 1);
INSERT INTO `course_chapter` VALUES (10, 'CRS-2025-002', '第二章：皮影人物造型设计', '学习皮影人物的造型特点和设计原理，了解不同角色的造型规律。', 2);
INSERT INTO `course_chapter` VALUES (11, 'CRS-2025-002', '第三章：皮影雕刻技法', '讲解皮影雕刻的工具使用和技法要点，演示雕刻过程。', 3);
INSERT INTO `course_chapter` VALUES (12, 'CRS-2025-002', '第四章：皮影着色工艺', '学习传统的皮影着色方法，掌握色彩搭配和上色技巧。', 4);
INSERT INTO `course_chapter` VALUES (13, 'CRS-2025-002', '第五章：皮影操纵基础', '学习皮影的操纵杆使用方法，掌握基本的操纵技巧。', 5);
INSERT INTO `course_chapter` VALUES (14, 'CRS-2025-002', '第六章：经典剧目学习', '通过《孙悟空三打白骨精》片段，学习完整的表演流程。', 6);
INSERT INTO `course_chapter` VALUES (15, 'CRS-2025-003', '第一章：蜀绣高级针法总览', '系统介绍蜀绣的各种高级针法及其应用场景。', 1);
INSERT INTO `course_chapter` VALUES (16, 'CRS-2025-003', '第二章：晕针技法详解', '深入讲解晕针技法，学习如何实现色彩的渐变过渡。', 2);
INSERT INTO `course_chapter` VALUES (17, 'CRS-2025-003', '第三章：铺针与掺针技法', '学习铺针和掺针的组合运用，创造丰富的绣面效果。', 3);
INSERT INTO `course_chapter` VALUES (18, 'CRS-2025-003', '第四章：传统与现代结合', '探讨如何将传统蜀绣技艺与现代设计理念相结合。', 4);
INSERT INTO `course_chapter` VALUES (19, 'CRS-2025-003', '第五章：创作实践指导', '指导学员进行独立创作，从构思到完成全程跟踪。', 5);
INSERT INTO `course_chapter` VALUES (20, 'CRS-2025-005', '第一章：西湖绸伞的历史传承', '介绍西湖绸伞的历史和文化价值，了解其在杭州传统工艺中的地位。', 1);
INSERT INTO `course_chapter` VALUES (21, 'CRS-2025-005', '第二章：竹骨制作技艺', '学习伞骨选材、削制、烘烤定型等传统工艺。', 2);
INSERT INTO `course_chapter` VALUES (22, 'CRS-2025-005', '第三章：绸面张糊工艺', '掌握绸布裁剪、张糊、固定等关键技术。', 3);
INSERT INTO `course_chapter` VALUES (23, 'CRS-2025-005', '第四章：彩绘装饰技法', '学习在伞面上绘制西湖十景等传统图案。', 4);
INSERT INTO `course_chapter` VALUES (24, 'CRS-2025-006', '第一章：青花瓷的艺术魅力', '了解青花瓷的历史、特点和艺术价值。', 1);
INSERT INTO `course_chapter` VALUES (25, 'CRS-2025-006', '第二章：青花料的调配', '学习青花料的成分、调配方法和浓度控制。', 2);
INSERT INTO `course_chapter` VALUES (26, 'CRS-2025-006', '第三章：毛笔运笔技巧', '掌握青花瓷绘画的专用毛笔使用方法和运笔要领。', 3);
INSERT INTO `course_chapter` VALUES (27, 'CRS-2025-006', '第四章：传统纹饰绘制', '学习缠枝莲、云龙纹等传统青花纹饰的绘制方法。', 4);
INSERT INTO `course_chapter` VALUES (28, 'CRS-2025-006', '第五章：作品创作实践', '指导学员完成一件完整的青花瓷绘画作品。', 5);
INSERT INTO `course_chapter` VALUES (29, 'CRS-2025-006', '测试', '111', 11);

-- ----------------------------
-- Table structure for heritage_item
-- ----------------------------
DROP TABLE IF EXISTS `heritage_item`;
CREATE TABLE `heritage_item`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作品ID(支持数字ID和UUID)',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类别',
  `region` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地区',
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '摘要',
  `description` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '描述',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态 0草稿 1待审 2已发布 3下架',
  `creator_id` bigint NULL DEFAULT NULL COMMENT '创建人',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_region_status`(`category` ASC, `region` ASC, `status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '非遗作品' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of heritage_item
-- ----------------------------
INSERT INTO `heritage_item` VALUES ('HI-2025-001', '苏绣·双面绣猫', '手工艺', '江苏苏州', '国家级非遗代表作', '双面绣猫是苏绣中的经典之作，正反两面绣出不同姿态的猫咪，毛发根根分明，眼神灵动传神。此作品采用传统苏绣技法，历时三个月完成，展现了苏绣\"精细雅洁\"的艺术特色。', 2, 1, '2024-03-15 10:00:00', '2024-03-15 10:00:00', '2025-10-16 15:33:05');
INSERT INTO `heritage_item` VALUES ('HI-2025-002', '西湖绸伞', '手工艺', '浙江杭州', '传统工艺精品', '西湖绸伞是杭州传统名产，以竹作骨，以绸张面，轻巧悦目，式样美观。伞面绘有西湖十景，色彩淡雅，构图精妙。此伞不仅实用，更是一件精美的工艺品，深受游客喜爱。', 2, 1, '2024-04-10 09:30:00', '2024-04-10 09:30:00', '2025-10-16 15:33:06');
INSERT INTO `heritage_item` VALUES ('HI-2025-003', '华县皮影戏·孙悟空三打白骨精', '戏曲', '陕西西安', '经典剧目', '《孙悟空三打白骨精》是陕西华县皮影戏的经典剧目。皮影人物造型生动，操纵技艺高超，配以传统秦腔唱腔，表演精彩绝伦。此剧展现了皮影戏的独特魅力，深受观众喜爱。', 2, 1, '2024-05-20 14:00:00', '2024-05-20 14:00:00', '2025-10-16 15:33:07');
INSERT INTO `heritage_item` VALUES ('HI-2025-004', '蜀绣·芙蓉鲤鱼', '手工艺', '四川成都', '蜀绣代表作', '芙蓉鲤鱼是蜀绣的经典题材，画面中芙蓉花开，鲤鱼嬉戏，寓意吉祥富贵。此作品针法细腻，色彩艳丽，充分展现了蜀绣\"针法严谨、片线光亮、色彩明快\"的艺术特点。', 2, 1, '2024-06-08 11:15:00', '2024-06-08 11:15:00', '2025-10-16 15:33:07');
INSERT INTO `heritage_item` VALUES ('HI-2025-005', '潍坊风筝·龙头蜈蚣', '手工艺', '山东潍坊', '风筝艺术珍品', '龙头蜈蚣风筝是潍坊风筝的代表作，全长百余米，由数百个腰节组成。放飞时如巨龙腾空，气势磅礴。此风筝制作工艺复杂，集扎制、糊裱、绘画于一体，是风筝艺术的集大成之作。', 2, 1, '2024-07-12 08:45:00', '2024-07-12 08:45:00', '2025-10-16 15:33:08');
INSERT INTO `heritage_item` VALUES ('HI-2025-006', '景德镇青花瓷', '手工艺', '江西景德镇', '瓷器精品', '青花瓷是景德镇传统名瓷，以钴料在瓷坯上绘画，罩以透明釉，经高温烧制而成。此件青花瓷瓶纹饰精美，釉色莹润，展现了景德镇制瓷技艺的高超水平。', 2, 1, '2025-10-16 15:33:25', '2024-08-20 10:30:00', '2025-10-16 15:33:09');

-- ----------------------------
-- Table structure for inheritor
-- ----------------------------
DROP TABLE IF EXISTS `inheritor`;
CREATE TABLE `inheritor`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '传承人ID(支持数字ID和UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '称号',
  `region` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地区',
  `bio` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '简介',
  `avatar_file_id` bigint NULL DEFAULT NULL COMMENT '头像文件',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_region_name`(`region` ASC, `name` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '传承人' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of inheritor
-- ----------------------------
INSERT INTO `inheritor` VALUES ('INH-2025-001', '张明德', '国家级非物质文化遗产代表性传承人', '江苏苏州', '张明德大师，1950年生于苏州，从事苏绣艺术60余年。其作品《双面绣·猫》曾获国际金奖，被誉为\"当代苏绣第一人\"。他致力于苏绣技艺的传承与创新，培养了众多优秀弟子，为苏绣艺术的发展做出了卓越贡献。', 98, '2023-01-15 10:00:00', '2024-06-20 15:30:00');
INSERT INTO `inheritor` VALUES ('INH-2025-002', '李秀英', '省级非物质文化遗产代表性传承人', '浙江杭州', '李秀英，杭州人，从事西湖绸伞制作40余年。她的绸伞以精湛的工艺和独特的图案设计著称，作品多次在国内外展览中获奖。李秀英坚持纯手工制作，传承古法技艺，同时融入现代审美，让传统绸伞焕发新的生命力。', 97, '2023-03-10 09:30:00', '2024-08-15 11:20:00');
INSERT INTO `inheritor` VALUES ('INH-2025-003', '王建国', '国家级非物质文化遗产代表性传承人', '陕西西安', '王建国，西安人，皮影戏表演艺术家，从艺50年。他精通皮影雕刻和表演，创作了大量优秀皮影作品。王建国致力于皮影戏的保护和传承，多次赴国外演出，向世界展示中国传统皮影艺术的魅力。', 96, '2023-05-20 14:00:00', '2024-09-10 16:45:00');
INSERT INTO `inheritor` VALUES ('INH-2025-004', '陈玉梅', '市级非物质文化遗产代表性传承人', '四川成都', '陈玉梅，成都人，蜀绣传承人，从事蜀绣艺术30年。她的作品色彩绚丽、针法细腻，多次在全国工艺美术展览中获奖。陈玉梅创办了蜀绣工作室，免费培训学员，为蜀绣技艺的传承培养了大批后继人才。', 94, '2023-07-08 11:15:00', '2024-10-05 10:00:00');
INSERT INTO `inheritor` VALUES ('INH-2025-005', '刘德华', '国家级非物质文化遗产代表性传承人', '山东潍坊', '刘德华，潍坊人，风筝制作大师，从事风筝制作技艺45年。他制作的龙头蜈蚣风筝长达100余米，曾在国际风筝节上引起轰动。刘德华不仅技艺精湛，还著有《潍坊风筝制作技艺》一书，为风筝技艺的传承留下宝贵资料!', 95, '2023-09-12 08:45:00', '2024-11-20 14:30:00');

-- ----------------------------
-- Table structure for inheritor_item
-- ----------------------------
DROP TABLE IF EXISTS `inheritor_item`;
CREATE TABLE `inheritor_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `inheritor_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '传承人ID',
  `item_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作品ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_inheritor_item`(`inheritor_id` ASC, `item_id` ASC) USING BTREE,
  INDEX `idx_item`(`item_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '传承人与作品关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of inheritor_item
-- ----------------------------
INSERT INTO `inheritor_item` VALUES (1, 'INH-2025-001', 'HI-2025-001');
INSERT INTO `inheritor_item` VALUES (2, 'INH-2025-002', 'HI-2025-002');
INSERT INTO `inheritor_item` VALUES (3, 'INH-2025-003', 'HI-2025-003');
INSERT INTO `inheritor_item` VALUES (4, 'INH-2025-004', 'HI-2025-004');
INSERT INTO `inheritor_item` VALUES (6, 'INH-2025-005', 'HI-2025-004');
INSERT INTO `inheritor_item` VALUES (5, 'INH-2025-005', 'HI-2025-005');

-- ----------------------------
-- Table structure for order_refund
-- ----------------------------
DROP TABLE IF EXISTS `order_refund`;
CREATE TABLE `order_refund`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `refund_amount` decimal(10, 2) NOT NULL COMMENT '退款金额',
  `refund_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '退款原因',
  `status` int NULL DEFAULT 0 COMMENT '退款状态 0待审核 1已批准 2已拒绝 3已退款 4已取消',
  `audit_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审核备注',
  `audit_user_id` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `audit_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `refund_time` datetime NULL DEFAULT NULL COMMENT '退款时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `audit_user_id`(`audit_user_id` ASC) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `order_refund_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `shop_order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_refund_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_refund_ibfk_3` FOREIGN KEY (`audit_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单退款表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_refund
-- ----------------------------
INSERT INTO `order_refund` VALUES (1, 3, 1, 388.00, '8888888888888', 0, NULL, NULL, NULL, NULL, '2025-11-25 10:45:13', '2025-11-25 10:45:13');
INSERT INTO `order_refund` VALUES (2, 5, 1, 2888.00, 'OKOKOKOKOKOK', 3, '1111', 2, '2025-11-28 16:37:14', '2025-11-28 16:37:14', '2025-11-28 16:29:00', '2025-11-28 16:29:00');
INSERT INTO `order_refund` VALUES (3, 6, 1, 18236.00, '11111111111111111111', 3, '111111111111', 2, '2025-11-28 16:43:15', '2025-11-28 16:43:15', '2025-11-28 16:43:05', '2025-11-28 16:43:05');

-- ----------------------------
-- Table structure for review_task
-- ----------------------------
DROP TABLE IF EXISTS `review_task`;
CREATE TABLE `review_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `biz_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'ITEM/ACTIVITY/COURSE',
  `biz_id` bigint NOT NULL COMMENT '业务ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '内容',
  `ai_suggestion` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'AI建议',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待审 1通过 2驳回',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_biz`(`biz_type` ASC, `biz_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '内容审核任务' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of review_task
-- ----------------------------

-- ----------------------------
-- Table structure for shop_category
-- ----------------------------
DROP TABLE IF EXISTS `shop_category`;
CREATE TABLE `shop_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父类目ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '类目名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_sort`(`parent_id` ASC, `sort` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商城类目' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of shop_category
-- ----------------------------
INSERT INTO `shop_category` VALUES (1, NULL, '传统手工艺品', 0, 0, '2025-10-15 10:27:01', '2025-10-15 10:31:25');
INSERT INTO `shop_category` VALUES (2, NULL, '非遗文创产品', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (3, NULL, '传统服饰', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (4, NULL, '民族乐器', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (5, NULL, '传统茶具', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (6, NULL, '书法用品', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (7, NULL, '传统首饰', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (8, NULL, '民间玩具', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (9, NULL, '传统食品', 0, 0, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (10, NULL, '文房四宝', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (11, NULL, '传统陶瓷', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (12, NULL, '刺绣制品', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (13, NULL, '木雕工艺', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (14, NULL, '金属工艺', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');
INSERT INTO `shop_category` VALUES (15, NULL, '竹编制品', 0, 1, '2025-10-15 10:27:01', '2025-10-15 10:27:01');

-- ----------------------------
-- Table structure for shop_order
-- ----------------------------
DROP TABLE IF EXISTS `shop_order`;
CREATE TABLE `shop_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `total_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  `pay_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已发货 3已完成 4已关闭',
  `pay_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'ALI/WECHAT/OTHER',
  `pay_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `receiver_address_id` bigint NULL DEFAULT NULL COMMENT '收货地址ID',
  `logistics_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物流单号',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_user_status_time`(`user_id` ASC, `status` ASC, `create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of shop_order
-- ----------------------------
INSERT INTO `shop_order` VALUES (1, '2025101512005100010577', 1, 388.00, 388.00, 4, 'ALI', '2025-10-15 13:00:59', 1, NULL, NULL, '2025-10-15 12:00:51', '2025-10-15 12:00:51');
INSERT INTO `shop_order` VALUES (2, '2025101517550500011988', 1, 388.00, 388.00, 3, 'ALI', '2025-10-15 17:55:08', 1, 'SY4567890111111', NULL, '2025-10-15 17:55:05', '2025-10-15 17:55:05');
INSERT INTO `shop_order` VALUES (3, '2025101614331400012599', 1, 388.00, 388.00, 1, 'ALI', '2025-10-16 14:33:33', 1, NULL, NULL, '2025-10-16 14:33:14', '2025-10-16 14:33:14');
INSERT INTO `shop_order` VALUES (4, '2025101614333800019271', 1, 388.00, 388.00, 4, NULL, NULL, 1, NULL, 'ces1', '2025-10-16 14:33:39', '2025-10-16 14:33:39');
INSERT INTO `shop_order` VALUES (5, '2025112816284300014877', 1, 2888.00, 2888.00, 1, 'ALI', '2025-11-28 16:28:47', 1, NULL, NULL, '2025-11-28 16:28:44', '2025-11-28 16:28:44');
INSERT INTO `shop_order` VALUES (6, '2025112816423100015606', 1, 18236.00, 18236.00, 1, 'ALI', '2025-11-28 16:43:01', 1, NULL, NULL, '2025-11-28 16:42:31', '2025-11-28 16:42:31');

-- ----------------------------
-- Table structure for shop_order_item
-- ----------------------------
DROP TABLE IF EXISTS `shop_order_item`;
CREATE TABLE `shop_order_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'SPU ID',
  `sku_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'SKU ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品标题',
  `sku_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SKU标题',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `quantity` int NOT NULL COMMENT '数量',
  `subtotal` decimal(10, 2) NOT NULL COMMENT '小计',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of shop_order_item
-- ----------------------------
INSERT INTO `shop_order_item` VALUES (1, 1, 'SP2025001', 'SP2025001', '苏绣双面绣团扇', '精美双面绣工艺，图案可随光线变化', 388.00, 1, 388.00);
INSERT INTO `shop_order_item` VALUES (2, 2, 'SP2025001', 'SP2025001', '苏绣双面绣团扇', '精美双面绣工艺，图案可随光线变化', 388.00, 1, 388.00);
INSERT INTO `shop_order_item` VALUES (3, 3, 'SP2025001', 'SP2025001', '苏绣双面绣团扇', '精美双面绣工艺，图案可随光线变化', 388.00, 1, 388.00);
INSERT INTO `shop_order_item` VALUES (4, 4, 'SP2025001', 'SP2025001', '苏绣双面绣团扇', '精美双面绣工艺，图案可随光线变化', 388.00, 1, 388.00);
INSERT INTO `shop_order_item` VALUES (5, 5, 'SP2025002', 'SP2025002', '苏绣山水画屏风', '四扇折叠屏风，展现江南水乡韵味', 2888.00, 1, 2888.00);
INSERT INTO `shop_order_item` VALUES (6, 6, 'SP2025001', 'SP2025001', '苏绣双面绣团扇', '精美双面绣工艺，图案可随光线变化', 388.00, 47, 18236.00);

-- ----------------------------
-- Table structure for shop_product
-- ----------------------------
DROP TABLE IF EXISTS `shop_product`;
CREATE TABLE `shop_product`  (
  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品ID(支持数字ID和UUID)',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品标题',
  `subtitle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '副标题',
  `category_id` bigint NOT NULL COMMENT '类目ID',
  `price` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '商品价格',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存数量',
  `detail` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详情',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_status`(`category_id` ASC, `status` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品SPU' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of shop_product
-- ----------------------------
INSERT INTO `shop_product` VALUES ('SP2025001', '苏绣双面绣团扇', '精美双面绣工艺，图案可随光线变化', 12, 388.00, 47, '<h3>产品介绍</h3>\r\n<p>采用传统苏绣工艺，双面绣制，正反两面图案不同但相互呼应。扇面采用优质真丝，绣线色彩丰富，层次分明。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>传承百年苏绣技艺</li>\r\n<li>双面异色绣法</li>\r\n<li>针脚细腻，图案精美</li>\r\n<li>适合收藏或送礼</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>尺寸：直径25cm<br/>材质：真丝+木质扇柄<br/>重量：约150g</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025002', '苏绣山水画屏风', '四扇折叠屏风，展现江南水乡韵味', 12, 2888.00, 19, '<h3><b style=\"\">产品介绍</b></h3>\n<p>四扇折叠式屏风，每扇独立绣制一幅江南山水画，合起来构成完整的山水长卷。采用传统苏绣针法，色彩过渡自然。</p>\n<h3>工艺特点</h3>\n<ul>\n<li>名师手工绣制</li>\n<li>画面层次丰富</li>\n<li>实木框架，可折叠收纳</li>\n<li>具有较高收藏价值</li>\n</ul>\n<h3>规格参数</h3>\n<p>展开尺寸：160cm×120cm<br>单扇尺寸：40cm×120cm<br>材质：真丝+实木框架</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025003', '青花瓷茶具套装', '经典青花纹样，适合日常使用', 11, 688.00, 100, '<h3>产品介绍</h3>\r\n<p>景德镇传统工艺制作，采用高岭土原料，纯手工绘制青花图案。套装包含茶壶、公道杯、品茗杯等，釉面光滑，质地细腻。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>1300℃高温烧制</li>\r\n<li>手工绘制青花图案</li>\r\n<li>釉色青翠明亮</li>\r\n<li>耐高温，易清洗</li>\r\n</ul>\r\n<h3>套装内容</h3>\r\n<p>茶壶×1、公道杯×1、品茗杯×6、茶盘×1</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025004', '粉彩花瓶', '传统粉彩工艺，色彩艳丽', 11, 1288.00, 30, '<h3>产品介绍</h3>\r\n<p>景德镇粉彩瓷代表作，采用传统粉彩工艺，色彩柔和艳丽，画面生动细腻。瓶身绘制牡丹花卉图案，寓意富贵吉祥。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>五彩粉彩工艺</li>\r\n<li>色彩层次丰富</li>\r\n<li>画工精细</li>\r\n<li>适合家居装饰</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>高度：35cm<br/>口径：12cm<br/>底径：15cm</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025005', '手工刺绣旗袍', '真丝面料，手工刺绣', 3, 1888.00, 25, '<h3>产品介绍</h3>\r\n<p>采用优质真丝面料，结合传统刺绣工艺，将花鸟图案绣于旗袍之上。版型优雅，做工精细，展现东方女性之美。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>真丝面料，舒适透气</li>\r\n<li>手工刺绣花卉图案</li>\r\n<li>传统盘扣设计</li>\r\n<li>量身定制服务</li>\r\n</ul>\r\n<h3>尺码说明</h3>\r\n<p>提供S、M、L、XL四个尺码，支持定制</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025006', '云锦围巾', '南京云锦工艺，色彩绚丽', 3, 888.00, 60, '<h3>产品介绍</h3>\r\n<p>采用南京云锦传统织造工艺，色彩绚丽，图案精美。真丝材质，轻盈柔软，四季皆宜。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>传统云锦织造技艺</li>\r\n<li>24K金线织入</li>\r\n<li>色彩华丽不褪色</li>\r\n<li>轻薄保暖</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>尺寸：180cm×65cm<br/>材质：真丝+金线<br/>重量：约120g</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025007', '黄杨木雕摆件', '传统木雕技艺，造型生动', 13, 1688.00, 15, '<h3>产品介绍</h3>\r\n<p>选用上等黄杨木，采用传统木雕技艺精心雕刻。人物造型生动，神态自然，细节处理精致。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>百年黄杨木材质</li>\r\n<li>传统手工雕刻</li>\r\n<li>细节精雕细琢</li>\r\n<li>具有收藏价值</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>高度：约25cm<br/>材质：黄杨木<br/>工艺：纯手工雕刻</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025008', '红木茶盘', '红木材质，实用美观', 13, 2688.00, 10, '<h3>产品介绍</h3>\r\n<p>选用优质红木制作，表面雕刻精美纹饰。设计合理，兼具实用性和观赏性，是茶道爱好者的理想选择。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>红木材质，质地坚硬</li>\r\n<li>手工雕刻花纹</li>\r\n<li>排水设计合理</li>\r\n<li>越用越有光泽</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>尺寸：60cm×40cm×8cm<br/>材质：红木<br/>重量：约5kg</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025009', '窗花剪纸套装', '传统剪纸艺术，喜庆吉祥', 1, 168.00, 200, '<h3>产品介绍</h3>\r\n<p>传统剪纸工艺，图案包含福字、喜字、生肖、花卉等多种吉祥图案。适合节日装饰，烘托喜庆氛围。</p>\r\n<h3>套装内容</h3>\r\n<ul>\r\n<li>大号窗花×6张</li>\r\n<li>中号窗花×12张</li>\r\n<li>小号窗花×18张</li>\r\n<li>双面胶贴×1套</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>材质：专用剪纸纸张<br/>工艺：手工剪纸<br/>包装：精美礼盒</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025010', '剪纸装饰画框', '精美剪纸作品，配精致画框', 1, 388.00, 80, '<h3>产品介绍</h3>\r\n<p>由剪纸艺术家精心创作，图案精美复杂，展现高超的剪纸技艺。配以实木画框，可直接悬挂装饰。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>艺术家原创作品</li>\r\n<li>纯手工剪纸</li>\r\n<li>图案精美细腻</li>\r\n<li>实木框装裱</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>画框尺寸：40cm×50cm<br/>剪纸尺寸：30cm×40cm<br/>材质：特制红纸+实木框</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025011', '福州脱胎漆器花瓶', '传统脱胎漆器工艺', 2, 2188.00, 12, '<h3>产品介绍</h3>\r\n<p>福州传统脱胎漆器工艺，历经数十道工序制作而成。漆面光滑如镜，色彩深邃，图案华丽。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>传统脱胎漆器技艺</li>\r\n<li>多层髹漆工艺</li>\r\n<li>表面光滑如镜</li>\r\n<li>轻巧坚固耐用</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>高度：30cm<br/>直径：15cm<br/>工艺：脱胎+多层髹漆</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025012', '漆器首饰盒', '精致小巧，实用美观', 2, 688.00, 40, '<h3>产品介绍</h3>\r\n<p>采用传统漆器工艺，外表绘制精美图案，内部分格设计合理。既可收纳首饰，也可作为装饰品摆放。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>天然大漆髹涂</li>\r\n<li>手绘装饰图案</li>\r\n<li>内部多格设计</li>\r\n<li>防潮防虫</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>尺寸：20cm×15cm×8cm<br/>材质：木胎+天然大漆<br/>内格：6格</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025013', '苗族银饰手镯', '纯银手工打造，民族特色浓郁', 7, 888.00, 35, '<h3>产品介绍</h3>\r\n<p>苗族传统银饰工艺，采用999纯银手工打造，图案精美，具有浓郁的民族特色。佩戴舒适，可调节尺寸。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>999纯银材质</li>\r\n<li>传统手工锻打</li>\r\n<li>民族图腾纹饰</li>\r\n<li>可调节开口设计</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>材质：999纯银<br/>重量：约30g<br/>内径：可调节</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025014', '银丝花丝镶嵌吊坠', '宫廷花丝工艺，精致华贵', 7, 1588.00, 20, '<h3>产品介绍</h3>\r\n<p>采用传统花丝镶嵌工艺，将细如发丝的银丝编织成精美图案。工艺复杂，制作精细，展现宫廷工艺之美。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>花丝镶嵌工艺</li>\r\n<li>999纯银材质</li>\r\n<li>手工编织图案</li>\r\n<li>镶嵌天然宝石</li>\r\n</ul>\r\n<h3>规格参数</h3>\r\n<p>吊坠尺寸：3cm×2cm<br/>材质：999纯银+天然玛瑙<br/>链长：45cm（可调）</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');
INSERT INTO `shop_product` VALUES ('SP2025015', '银制茶具套装', '纯银茶具，养生健康', 5, 3888.00, 8, '<h3>产品介绍</h3>\r\n<p>采用999纯银制作，传统银器工艺。银具有杀菌功能，用于泡茶更健康。外观典雅，做工精致。</p>\r\n<h3>工艺特点</h3>\r\n<ul>\r\n<li>999纯银材质</li>\r\n<li>手工锻打成型</li>\r\n<li>表面雕刻纹饰</li>\r\n<li>具有保健作用</li>\r\n</ul>\r\n<h3>套装内容</h3>\r\n<p>银壶×1、银杯×6、银茶叶罐×1<br/>总重：约500g<br/>配精美礼盒</p>', 1, '2025-10-15 11:30:12', '2025-10-15 11:30:12');

-- ----------------------------
-- Table structure for sys_file_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_file_info`;
CREATE TABLE `sys_file_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '原始文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件访问路径',
  `file_size` bigint NOT NULL COMMENT '文件大小(字节)',
  `file_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件类型(IMG/PDF/TXT/AUDIO/VIDEO)',
  `business_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '业务类型',
  `business_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '业务对象ID(支持数字ID和UUID)',
  `business_field` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '业务字段名',
  `upload_user_id` bigint NULL DEFAULT NULL COMMENT '上传用户ID',
  `is_temp` tinyint(1) NULL DEFAULT 0 COMMENT '是否临时文件(0:否 1:是)',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态(0:删除 1:正常)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间(临时文件)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_business`(`business_type` ASC, `business_id` ASC) USING BTREE,
  INDEX `idx_business_field`(`business_type` ASC, `business_id` ASC, `business_field` ASC) USING BTREE,
  INDEX `idx_upload_user`(`upload_user_id` ASC) USING BTREE,
  INDEX `idx_is_temp`(`is_temp` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_file_path`(`file_path` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 112 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件信息表-精简版' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_file_info
-- ----------------------------
INSERT INTO `sys_file_info` VALUES (1, 'Order_17_2025-08-05.pdf', '/files/bussiness/commom/1754455568488.pdf', 2475, 'PDF', 'POST_CONTENT', '1', NULL, NULL, 0, 1, '2025-08-06 12:46:08', NULL);
INSERT INTO `sys_file_info` VALUES (2, 'Order_17_2025-08-05.pdf', '/files/temp/1754455575039.pdf', 2475, 'PDF', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 12:46:15', '2025-08-07 12:46:15');
INSERT INTO `sys_file_info` VALUES (3, '00ed38237e96399fb9b285e4e084a8cc.jpg', '/files/bussiness/commom/1754457218549.jpg', 110223, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 13:13:39', NULL);
INSERT INTO `sys_file_info` VALUES (4, '00ed38237e96399fb9b285e4e084a8cc.jpg', '/files/bussiness/user_avatar/1754457262346.jpg', 110223, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 13:14:22', NULL);
INSERT INTO `sys_file_info` VALUES (5, 'dfed78e1ed4e5273f58f32e4de64978f.jpg', '/files/bussiness/user_avatar/1754492097639.jpg', 1450982, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 22:54:58', NULL);
INSERT INTO `sys_file_info` VALUES (6, 'dfed78e1ed4e5273f58f32e4de64978f.jpg', '/files/bussiness/user_avatar/1754492222711.jpg', 1450982, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 22:57:03', NULL);
INSERT INTO `sys_file_info` VALUES (7, 'dfed78e1ed4e5273f58f32e4de64978f.jpg', '/files/bussiness/user_avatar/1754492428708.jpg', 1450982, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:00:29', NULL);
INSERT INTO `sys_file_info` VALUES (8, 'ef501eba9cc3b9f54b23ed69042525ab.jpg', '/files/bussiness/user_avatar/1754492449186.jpg', 1529255, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:00:49', NULL);
INSERT INTO `sys_file_info` VALUES (9, 'dfed78e1ed4e5273f58f32e4de64978f.jpg', '/files/bussiness/user_avatar/1754492704318.jpg', 1450982, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:05:04', NULL);
INSERT INTO `sys_file_info` VALUES (10, 'dfed78e1ed4e5273f58f32e4de64978f.jpg', '/files/bussiness/user_avatar/1754492705906.jpg', 1450982, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:05:06', NULL);
INSERT INTO `sys_file_info` VALUES (11, 'ef501eba9cc3b9f54b23ed69042525ab.jpg', '/files/bussiness/user_avatar/1754492751318.jpg', 1529255, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:05:51', NULL);
INSERT INTO `sys_file_info` VALUES (12, 'ef501eba9cc3b9f54b23ed69042525ab.jpg', '/files/bussiness/user_avatar/1754492773457.jpg', 1529255, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:06:13', NULL);
INSERT INTO `sys_file_info` VALUES (13, 'ef501eba9cc3b9f54b23ed69042525ab.jpg', '/files/bussiness/user_avatar/1754493860374.jpg', 1529255, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:24:20', NULL);
INSERT INTO `sys_file_info` VALUES (14, '00ed38237e96399fb9b285e4e084a8cc.jpg', '/files/bussiness/user_avatar/1754493867481.jpg', 110223, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:24:27', NULL);
INSERT INTO `sys_file_info` VALUES (15, '00ed38237e96399fb9b285e4e084a8cc.jpg', '/files/bussiness/user_avatar/1754493907293.jpg', 110223, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:25:07', NULL);
INSERT INTO `sys_file_info` VALUES (16, '00ed38237e96399fb9b285e4e084a8cc.jpg', '/files/bussiness/user_avatar/1754493908326.jpg', 110223, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:25:08', NULL);
INSERT INTO `sys_file_info` VALUES (17, '00ed38237e96399fb9b285e4e084a8cc.jpg', '/files/bussiness/user_avatar/1754493909188.jpg', 110223, 'IMG', 'USER_AVATAR', '1', NULL, NULL, 0, 0, '2025-08-06 23:25:09', NULL);
INSERT INTO `sys_file_info` VALUES (19, 'Untitl1ed.jpg', '/files/bussiness/user_avatar/1759645666149.jpg', 7255, 'IMG', 'USER_AVATAR', '4', 'avatar', 4, 0, 1, '2025-10-05 14:27:46', NULL);
INSERT INTO `sys_file_info` VALUES (21, '172472bb-5d07-4b3c-b2bf-3517d129faf1.jpg', '/files/bussiness/inheritor/1760421025095.jpg', 283191, 'IMG', 'INHERITOR', 'b9f4f98d-fc80-4dc2-8e42-34aeec6cfc95', 'avatar', 2, 0, 1, '2025-10-14 13:50:25', NULL);
INSERT INTO `sys_file_info` VALUES (22, '屏幕录制 2025-10-13 202510.mp4', '/files/bussiness/course_chapter/1760427875549.mp4', 73573187, 'VIDEO', 'COURSE_CHAPTER', '25', 'video', 2, 0, 0, '2025-10-14 15:44:36', NULL);
INSERT INTO `sys_file_info` VALUES (23, '屏幕录制 2025-10-14 092537.mp4', '/files/bussiness/course_chapter/1760428148233.mp4', 74430819, 'VIDEO', 'COURSE_CHAPTER', '25', 'video', 2, 0, 0, '2025-10-14 15:49:08', NULL);
INSERT INTO `sys_file_info` VALUES (24, '屏幕录制 2025-10-14 092537.mp4', '/files/bussiness/course_chapter/1760428168517.mp4', 74430819, 'VIDEO', 'COURSE_CHAPTER', '29', 'video', 2, 0, 1, '2025-10-14 15:49:29', NULL);
INSERT INTO `sys_file_info` VALUES (27, '微信图片_20251014211713_24_2.jpg', '/files/bussiness/shop_product/1760504727280.jpg', 125110, 'IMG', 'SHOP_PRODUCT', 'SP2025001', 'cover', 2, 0, 1, '2025-10-15 13:05:27', NULL);
INSERT INTO `sys_file_info` VALUES (28, '微信图片_20251015184850_31_2.jpg', '/files/bussiness/user_avatar/1760597630606.jpg', 84624, 'IMG', 'USER_AVATAR', '2', 'avatar', 2, 0, 1, '2025-10-16 14:53:51', NULL);
INSERT INTO `sys_file_info` VALUES (29, 'u=1058160184,2964467746&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597694529.jpg', 50541, 'IMG', 'SHOP_PRODUCT', 'SP2025001', 'cover', 2, 0, 1, '2025-10-16 14:54:55', NULL);
INSERT INTO `sys_file_info` VALUES (31, 'u=1149171703,1570388871&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597720939.jpg', 94718, 'IMG', 'SHOP_PRODUCT', 'SP2025001', 'images', 2, 0, 1, '2025-10-16 14:55:21', NULL);
INSERT INTO `sys_file_info` VALUES (32, 'u=1058160184,2964467746&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597723165.jpg', 50541, 'IMG', 'SHOP_PRODUCT', 'SP2025001', 'images', 2, 0, 1, '2025-10-16 14:55:23', NULL);
INSERT INTO `sys_file_info` VALUES (33, 'u=2015612878,2668435713&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597758961.jpg', 153027, 'IMG', 'SHOP_PRODUCT', 'SP2025002', 'cover', 2, 0, 1, '2025-10-16 14:55:59', NULL);
INSERT INTO `sys_file_info` VALUES (34, 'u=1599688236,2992641828&fm=253&fmt=auto&app=138&f=JPEG.webp', '/files/bussiness/shop_product/1760597762614.webp', 35496, 'IMG', 'SHOP_PRODUCT', 'SP2025002', 'cover', 2, 0, 1, '2025-10-16 14:56:03', NULL);
INSERT INTO `sys_file_info` VALUES (35, 'u=2015612878,2668435713&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597765526.jpg', 153027, 'IMG', 'SHOP_PRODUCT', 'SP2025002', 'images', 2, 0, 1, '2025-10-16 14:56:06', NULL);
INSERT INTO `sys_file_info` VALUES (36, 'u=1875615521,3084869711&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597768150.jpg', 143618, 'IMG', 'SHOP_PRODUCT', 'SP2025002', 'images', 2, 0, 1, '2025-10-16 14:56:08', NULL);
INSERT INTO `sys_file_info` VALUES (37, 'u=1169721685,2026102244&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597771179.jpg', 127215, 'IMG', 'SHOP_PRODUCT', 'SP2025002', 'images', 2, 0, 1, '2025-10-16 14:56:11', NULL);
INSERT INTO `sys_file_info` VALUES (38, 'u=1797272469,1127044554&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597808959.jpg', 64709, 'IMG', 'SHOP_PRODUCT', 'SP2025003', 'cover', 2, 0, 1, '2025-10-16 14:56:49', NULL);
INSERT INTO `sys_file_info` VALUES (39, 'u=372820068,2424521360&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597824982.jpg', 87109, 'IMG', 'SHOP_PRODUCT', 'SP2025003', 'cover', 2, 0, 1, '2025-10-16 14:57:05', NULL);
INSERT INTO `sys_file_info` VALUES (40, 'u=3513569692,3593762330&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597828789.jpg', 53536, 'IMG', 'SHOP_PRODUCT', 'SP2025003', 'images', 2, 0, 1, '2025-10-16 14:57:09', NULL);
INSERT INTO `sys_file_info` VALUES (41, 'u=714462183,2775695629&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597831506.jpg', 75668, 'IMG', 'SHOP_PRODUCT', 'SP2025003', 'images', 2, 0, 1, '2025-10-16 14:57:12', NULL);
INSERT INTO `sys_file_info` VALUES (42, 'u=1797272469,1127044554&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760597833746.jpg', 64709, 'IMG', 'SHOP_PRODUCT', 'SP2025003', 'images', 2, 0, 1, '2025-10-16 14:57:14', NULL);
INSERT INTO `sys_file_info` VALUES (43, '3.png', '/files/bussiness/shop_product/1760597866871.png', 944546, 'IMG', 'SHOP_PRODUCT', 'SP2025004', 'cover', 2, 0, 1, '2025-10-16 14:57:47', NULL);
INSERT INTO `sys_file_info` VALUES (44, '2.png', '/files/bussiness/shop_product/1760597868940.png', 2804646, 'IMG', 'SHOP_PRODUCT', 'SP2025004', 'images', 2, 0, 1, '2025-10-16 14:57:49', NULL);
INSERT INTO `sys_file_info` VALUES (45, '1.png', '/files/bussiness/shop_product/1760597871093.png', 2555651, 'IMG', 'SHOP_PRODUCT', 'SP2025004', 'images', 2, 0, 1, '2025-10-16 14:57:51', NULL);
INSERT INTO `sys_file_info` VALUES (46, '0.png', '/files/bussiness/shop_product/1760597873336.png', 1722011, 'IMG', 'SHOP_PRODUCT', 'SP2025004', 'images', 2, 0, 1, '2025-10-16 14:57:53', NULL);
INSERT INTO `sys_file_info` VALUES (47, 'fdBng0OovlVaQD3pnlIdKoEAVRqFafBCH1qQO5J9wDEAaGLFK2UZX6tD3t_NHVhu.jpg', '/files/bussiness/shop_product/1760597902056.jpg', 781626, 'IMG', 'SHOP_PRODUCT', 'SP2025005', 'cover', 2, 0, 1, '2025-10-16 14:58:22', NULL);
INSERT INTO `sys_file_info` VALUES (48, 'VBmqWPJ7TDttlVqcM2cGtJXR4fdnhlVxKTdxgEKUyvcllHYhj0p-pkM0f8Jv7b4e.jpg', '/files/bussiness/shop_product/1760597903989.jpg', 772943, 'IMG', 'SHOP_PRODUCT', 'SP2025005', 'images', 2, 0, 1, '2025-10-16 14:58:24', NULL);
INSERT INTO `sys_file_info` VALUES (49, '-TDNNK3_vYil8-JXt6kWHhd9RtxaKEWRPkcgXVbf0r05bOnZKOdSCotT5V-jF35h.jpg', '/files/bussiness/shop_product/1760597906139.jpg', 1029666, 'IMG', 'SHOP_PRODUCT', 'SP2025005', 'images', 2, 0, 1, '2025-10-16 14:58:26', NULL);
INSERT INTO `sys_file_info` VALUES (50, 'd6xFNJmYBCdmmCxMvJJzk7KzPEmzEhFvKg0zeblwQIFt8HHXZBGD9g9R-cfMaIzW.jpg', '/files/bussiness/shop_product/1760597908206.jpg', 683277, 'IMG', 'SHOP_PRODUCT', 'SP2025005', 'images', 2, 0, 1, '2025-10-16 14:58:28', NULL);
INSERT INTO `sys_file_info` VALUES (51, 'u=962324951,2247606859&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760597935291.jpg', 104829, 'IMG', 'SHOP_PRODUCT', 'SP2025006', 'cover', 2, 0, 1, '2025-10-16 14:58:55', NULL);
INSERT INTO `sys_file_info` VALUES (52, 'u=2958312170,3525211253&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760597937266.jpg', 53155, 'IMG', 'SHOP_PRODUCT', 'SP2025006', 'images', 2, 0, 1, '2025-10-16 14:58:57', NULL);
INSERT INTO `sys_file_info` VALUES (53, 'u=3900500435,147031880&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760597939288.jpg', 34543, 'IMG', 'SHOP_PRODUCT', 'SP2025006', 'images', 2, 0, 1, '2025-10-16 14:58:59', NULL);
INSERT INTO `sys_file_info` VALUES (54, 'u=707150258,3569977151&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760597942015.jpg', 71558, 'IMG', 'SHOP_PRODUCT', 'SP2025006', 'images', 2, 0, 1, '2025-10-16 14:59:02', NULL);
INSERT INTO `sys_file_info` VALUES (55, '3 (1).png', '/files/bussiness/shop_product/1760597974026.png', 689588, 'IMG', 'SHOP_PRODUCT', 'SP2025007', 'cover', 2, 0, 1, '2025-10-16 14:59:34', NULL);
INSERT INTO `sys_file_info` VALUES (56, '2 (1).png', '/files/bussiness/shop_product/1760597976301.png', 842782, 'IMG', 'SHOP_PRODUCT', 'SP2025007', 'images', 2, 0, 1, '2025-10-16 14:59:36', NULL);
INSERT INTO `sys_file_info` VALUES (57, '1 (1).png', '/files/bussiness/shop_product/1760597978445.png', 1328310, 'IMG', 'SHOP_PRODUCT', 'SP2025007', 'images', 2, 0, 1, '2025-10-16 14:59:38', NULL);
INSERT INTO `sys_file_info` VALUES (58, '0 (1).png', '/files/bussiness/shop_product/1760597980399.png', 827147, 'IMG', 'SHOP_PRODUCT', 'SP2025007', 'images', 2, 0, 1, '2025-10-16 14:59:40', NULL);
INSERT INTO `sys_file_info` VALUES (59, 'u=2347389562,2110877568&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598008801.jpg', 137855, 'IMG', 'SHOP_PRODUCT', 'SP2025008', 'cover', 2, 0, 1, '2025-10-16 15:00:09', NULL);
INSERT INTO `sys_file_info` VALUES (60, 'u=2426535412,3146361557&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598010928.jpg', 170877, 'IMG', 'SHOP_PRODUCT', 'SP2025008', 'images', 2, 0, 1, '2025-10-16 15:00:11', NULL);
INSERT INTO `sys_file_info` VALUES (61, 'u=138349232,1982119062&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598013118.jpg', 160143, 'IMG', 'SHOP_PRODUCT', 'SP2025008', 'images', 2, 0, 1, '2025-10-16 15:00:13', NULL);
INSERT INTO `sys_file_info` VALUES (62, 'u=1037108904,2682126211&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598015070.jpg', 136785, 'IMG', 'SHOP_PRODUCT', 'SP2025008', 'images', 2, 0, 1, '2025-10-16 15:00:15', NULL);
INSERT INTO `sys_file_info` VALUES (63, 'u=3527869794,3824443034&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760598050407.jpg', 66082, 'IMG', 'SHOP_PRODUCT', 'SP2025009', 'cover', 2, 0, 1, '2025-10-16 15:00:50', NULL);
INSERT INTO `sys_file_info` VALUES (64, 'u=4089257857,3836838977&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760598052293.jpg', 65550, 'IMG', 'SHOP_PRODUCT', 'SP2025009', 'images', 2, 0, 1, '2025-10-16 15:00:52', NULL);
INSERT INTO `sys_file_info` VALUES (65, 'u=2643923843,1057721444&fm=224&app=112&f=JPEG.jpg', '/files/bussiness/shop_product/1760598054418.jpg', 51018, 'IMG', 'SHOP_PRODUCT', 'SP2025009', 'images', 2, 0, 1, '2025-10-16 15:00:54', NULL);
INSERT INTO `sys_file_info` VALUES (66, 'u=705049400,564628817&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598097217.jpg', 51039, 'IMG', 'SHOP_PRODUCT', 'SP2025010', 'cover', 2, 0, 1, '2025-10-16 15:01:37', NULL);
INSERT INTO `sys_file_info` VALUES (67, 'u=4127414167,574391162&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598099587.jpg', 40030, 'IMG', 'SHOP_PRODUCT', 'SP2025010', 'images', 2, 0, 1, '2025-10-16 15:01:40', NULL);
INSERT INTO `sys_file_info` VALUES (68, 'u=664695959,3855990336&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598102053.jpg', 49921, 'IMG', 'SHOP_PRODUCT', 'SP2025010', 'images', 2, 0, 1, '2025-10-16 15:01:42', NULL);
INSERT INTO `sys_file_info` VALUES (69, 'u=2877670200,3730110822&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598107549.jpg', 48566, 'IMG', 'SHOP_PRODUCT', 'SP2025010', 'images', 2, 0, 1, '2025-10-16 15:01:48', NULL);
INSERT INTO `sys_file_info` VALUES (70, 'u=1545163734,3388738620&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598135594.jpg', 28674, 'IMG', 'SHOP_PRODUCT', 'SP2025011', 'cover', 2, 0, 1, '2025-10-16 15:02:16', NULL);
INSERT INTO `sys_file_info` VALUES (71, 'u=1470117578,3434681847&fm=3074&app=3074&f=JPEG.jpg', '/files/bussiness/shop_product/1760598137691.jpg', 151370, 'IMG', 'SHOP_PRODUCT', 'SP2025011', 'images', 2, 0, 1, '2025-10-16 15:02:18', NULL);
INSERT INTO `sys_file_info` VALUES (72, 'u=2460199516,2440964382&fm=3074&app=3074&f=JPEG.jpg', '/files/bussiness/shop_product/1760598139852.jpg', 192933, 'IMG', 'SHOP_PRODUCT', 'SP2025011', 'images', 2, 0, 1, '2025-10-16 15:02:20', NULL);
INSERT INTO `sys_file_info` VALUES (73, 'u=588014868,1846841068&fm=3074&app=3074&f=JPEG.jpg', '/files/bussiness/shop_product/1760598142224.jpg', 141064, 'IMG', 'SHOP_PRODUCT', 'SP2025011', 'images', 2, 0, 1, '2025-10-16 15:02:22', NULL);
INSERT INTO `sys_file_info` VALUES (74, '2 (2).png', '/files/bussiness/shop_product/1760598172034.png', 1223737, 'IMG', 'SHOP_PRODUCT', 'SP2025012', 'cover', 2, 0, 1, '2025-10-16 15:02:52', NULL);
INSERT INTO `sys_file_info` VALUES (75, '1 (2).png', '/files/bussiness/shop_product/1760598174318.png', 1069326, 'IMG', 'SHOP_PRODUCT', 'SP2025012', 'images', 2, 0, 1, '2025-10-16 15:02:54', NULL);
INSERT INTO `sys_file_info` VALUES (76, '0 (2).png', '/files/bussiness/shop_product/1760598176456.png', 989101, 'IMG', 'SHOP_PRODUCT', 'SP2025012', 'images', 2, 0, 1, '2025-10-16 15:02:56', NULL);
INSERT INTO `sys_file_info` VALUES (77, '2 (3).png', '/files/bussiness/shop_product/1760598203203.png', 1700160, 'IMG', 'SHOP_PRODUCT', 'SP2025013', 'cover', 2, 0, 1, '2025-10-16 15:03:23', NULL);
INSERT INTO `sys_file_info` VALUES (78, '1 (3).png', '/files/bussiness/shop_product/1760598205306.png', 1940970, 'IMG', 'SHOP_PRODUCT', 'SP2025013', 'images', 2, 0, 1, '2025-10-16 15:03:25', NULL);
INSERT INTO `sys_file_info` VALUES (79, '0 (3).png', '/files/bussiness/shop_product/1760598207280.png', 1830200, 'IMG', 'SHOP_PRODUCT', 'SP2025013', 'images', 2, 0, 1, '2025-10-16 15:03:27', NULL);
INSERT INTO `sys_file_info` VALUES (80, 'u=2662163293,1074052787&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598231579.jpg', 37352, 'IMG', 'SHOP_PRODUCT', 'SP2025014', 'cover', 2, 0, 1, '2025-10-16 15:03:52', NULL);
INSERT INTO `sys_file_info` VALUES (81, 'u=3006659512,203468639&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598233437.jpg', 52556, 'IMG', 'SHOP_PRODUCT', 'SP2025014', 'images', 2, 0, 1, '2025-10-16 15:03:53', NULL);
INSERT INTO `sys_file_info` VALUES (82, 'u=1767503272,2517600863&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598235561.jpg', 48212, 'IMG', 'SHOP_PRODUCT', 'SP2025014', 'images', 2, 0, 1, '2025-10-16 15:03:56', NULL);
INSERT INTO `sys_file_info` VALUES (83, 'u=544359031,1141617650&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598260412.jpg', 83201, 'IMG', 'SHOP_PRODUCT', 'SP2025015', 'cover', 2, 0, 1, '2025-10-16 15:04:20', NULL);
INSERT INTO `sys_file_info` VALUES (84, 'u=3431837821,1464737300&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598263906.jpg', 71164, 'IMG', 'SHOP_PRODUCT', 'SP2025015', 'cover', 2, 0, 1, '2025-10-16 15:04:24', NULL);
INSERT INTO `sys_file_info` VALUES (85, 'u=544359031,1141617650&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598266456.jpg', 83201, 'IMG', 'SHOP_PRODUCT', 'SP2025015', 'images', 2, 0, 1, '2025-10-16 15:04:26', NULL);
INSERT INTO `sys_file_info` VALUES (86, 'u=1658410349,2878783203&fm=253&app=138&f=JPEG.jpg', '/files/bussiness/shop_product/1760598270406.jpg', 69348, 'IMG', 'SHOP_PRODUCT', 'SP2025015', 'images', 2, 0, 1, '2025-10-16 15:04:30', NULL);
INSERT INTO `sys_file_info` VALUES (88, 'fd128c57bddd89bf1b719e7b101e5faf.jpeg', '/files/bussiness/activity/1760598331426.jpeg', 4172534, 'IMG', 'ACTIVITY', 'ACT-2025-005', 'cover', 2, 0, 1, '2025-10-16 15:05:31', NULL);
INSERT INTO `sys_file_info` VALUES (89, 'f01b31be8a06417e9001ebcb64acc4a7.webp', '/files/bussiness/activity/1760598348109.webp', 48468, 'IMG', 'ACTIVITY', 'ACT-2025-004', 'cover', 2, 0, 1, '2025-10-16 15:05:48', NULL);
INSERT INTO `sys_file_info` VALUES (90, '202405141004053462.jpeg', '/files/bussiness/activity/1760598369296.jpeg', 1804381, 'IMG', 'ACTIVITY', 'ACT-2025-001', 'cover', 2, 0, 1, '2025-10-16 15:06:09', NULL);
INSERT INTO `sys_file_info` VALUES (91, '6f072ea964f04262aa07e46ae31d8eb3.webp', '/files/bussiness/activity/1760598388955.webp', 377088, 'IMG', 'ACTIVITY', 'ACT-2025-002', 'cover', 2, 0, 1, '2025-10-16 15:06:29', NULL);
INSERT INTO `sys_file_info` VALUES (92, '37d12f2eb9389b503db8d6378a35e5dde7116e0b.jpg', '/files/bussiness/activity/1760598425660.jpg', 4091273, 'IMG', 'ACTIVITY', 'ACT-2025-003', 'cover', 2, 0, 1, '2025-10-16 15:07:06', NULL);
INSERT INTO `sys_file_info` VALUES (94, 'e86eaf2735635662af8f030fdbae6383.jpeg', '/files/bussiness/inheritor/1760598546765.jpeg', 74306, 'IMG', 'INHERITOR', 'INH-2025-004', 'avatar', 2, 0, 1, '2025-10-16 15:09:07', NULL);
INSERT INTO `sys_file_info` VALUES (95, 'a4d52a0022cfeaf6299ab0663fa669dd.jpeg', '/files/bussiness/inheritor/1760598551991.jpeg', 55551, 'IMG', 'INHERITOR', 'INH-2025-005', 'avatar', 2, 0, 1, '2025-10-16 15:09:12', NULL);
INSERT INTO `sys_file_info` VALUES (96, 'dd662c1ab5c182b2b66c7ce8fc2b798b.jpeg', '/files/bussiness/inheritor/1760598567833.jpeg', 1486586, 'IMG', 'INHERITOR', 'INH-2025-003', 'avatar', 2, 0, 1, '2025-10-16 15:09:28', NULL);
INSERT INTO `sys_file_info` VALUES (97, '11aa3ed9571d3e7bc5f92f8796141416.jpeg', '/files/bussiness/inheritor/1760598584591.jpeg', 11799, 'IMG', 'INHERITOR', 'INH-2025-002', 'avatar', 2, 0, 1, '2025-10-16 15:09:45', NULL);
INSERT INTO `sys_file_info` VALUES (98, '3c406445c21f5e8d8b9622bdbb872b0e.jpeg', '/files/bussiness/inheritor/1760598599968.jpeg', 95508, 'IMG', 'INHERITOR', 'INH-2025-001', 'avatar', 2, 0, 1, '2025-10-16 15:10:00', NULL);
INSERT INTO `sys_file_info` VALUES (99, '3c406445c21f5e8d8b9622bdbb872b0e.jpeg', '/files/bussiness/heritage_item/1760600058598.jpeg', 95508, 'IMG', 'HERITAGE_ITEM', '4616153a-3092-447d-ad6b-1f7bf3b10da6', 'media', 2, 0, 1, '2025-10-16 15:34:19', NULL);
INSERT INTO `sys_file_info` VALUES (101, '3c406445c21f5e8d8b9622bdbb872b0e.jpeg', '/files/bussiness/heritage_item/1760600084068.jpeg', 95508, 'IMG', 'HERITAGE_ITEM', '205a7e4a-1cf9-41a1-ade9-1b29350eccfd', 'media', 2, 0, 1, '2025-10-16 15:34:44', NULL);
INSERT INTO `sys_file_info` VALUES (103, 'b3d059f20dbae7c5bd2c84ed10861387.jpeg', '/files/bussiness/heritage_item/1760602486146.jpeg', 92147, 'IMG', 'HERITAGE_ITEM', 'HI-2025-005', 'cover', 2, 0, 1, '2025-10-16 16:14:46', NULL);
INSERT INTO `sys_file_info` VALUES (104, '2bf20db71f38b180a77d1bc51fc4181e.jpeg', '/files/bussiness/heritage_item/1760602505677.jpeg', 118389, 'IMG', 'HERITAGE_ITEM', 'HI-2025-004', 'cover', 2, 0, 1, '2025-10-16 16:15:06', NULL);
INSERT INTO `sys_file_info` VALUES (105, 'ce401338cb1dec62812679b57622735d.jpeg', '/files/bussiness/heritage_item/1760602527638.jpeg', 46994, 'IMG', 'HERITAGE_ITEM', 'HI-2025-003', 'cover', 2, 0, 1, '2025-10-16 16:15:28', NULL);
INSERT INTO `sys_file_info` VALUES (106, '37f9da1e7e9aac050cd1c4a331b535c1.jpeg', '/files/bussiness/heritage_item/1760602548983.jpeg', 230822, 'IMG', 'HERITAGE_ITEM', 'HI-2025-002', 'cover', 2, 0, 1, '2025-10-16 16:15:49', NULL);
INSERT INTO `sys_file_info` VALUES (107, '8d4143048f738a0babfb6263ca5a6db2.jpg', '/files/bussiness/heritage_item/1760602574790.jpg', 128487, 'IMG', 'HERITAGE_ITEM', 'HI-2025-001', 'cover', 2, 0, 1, '2025-10-16 16:16:15', NULL);
INSERT INTO `sys_file_info` VALUES (108, '微信图片_20251015184850_31_2.jpg', '/files/bussiness/user_avatar/1760602852413.jpg', 84624, 'IMG', 'USER_AVATAR', '1', 'avatar', 1, 0, 1, '2025-10-16 16:20:52', NULL);
INSERT INTO `sys_file_info` VALUES (109, '496e1ea50020d812629def7ca8c0de50.jpeg', '/files/bussiness/heritage_item/1763560183564.jpeg', 72285, 'IMG', 'HERITAGE_ITEM', 'HI-2025-006', 'cover', 2, 0, 1, '2025-11-19 21:49:44', NULL);
INSERT INTO `sys_file_info` VALUES (110, '28dff740377e23a1020522ef7da9e8fd.jpeg', '/files/bussiness/heritage_item/1763560188542.jpeg', 68948, 'IMG', 'HERITAGE_ITEM', 'HI-2025-006', 'media', 2, 0, 1, '2025-11-19 21:49:49', NULL);
INSERT INTO `sys_file_info` VALUES (111, 'fde762b0f0caacfab2e1af29c908d41c.jpeg', '/files/bussiness/activity/1763560209177.jpeg', 80794, 'IMG', 'ACTIVITY', 'ACT-2025-006', 'cover', 2, 0, 1, '2025-11-19 21:50:09', NULL);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(加密存储)',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `user_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色code',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '姓名',
  `avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态(0:禁用,1:正常)',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '性别',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'test', '$2a$10$iul6jocLsH.A4gN1QUpgDexDq6KO89syHjUkRD3NbA1L6CTVrNRMO', '1796145118@qq.com', '15345678111', 'USER', '半夜撕代码', '/files/bussiness/user_avatar/1760602852413.jpg', 1, '2025-05-14 10:03:12', '2025-11-19 22:22:25', '男');
INSERT INTO `user` VALUES (2, 'admin', '$2a$10$MRZiSAGYka7R/zBZIBNKiujYcj.pJmPs2BVdyjyRYv/LhP1j3p3sG', '123456789@qq.com', '13345678910', 'ADMIN', 'admin', '/files/bussiness/user_avatar/1760597630606.jpg', 1, '2025-05-14 11:05:08', '2025-11-19 22:22:11', '男');
INSERT INTO `user` VALUES (4, 'test1', '$2a$10$J6yZdWd5vbHbLQL6Pz8JKeW2kh1Je4KlqEtn5NVJb0tqFrG4HLQDK', '1111@qq.com', '13123456789', 'USER', NULL, '/files/bussiness/user_avatar/1759645666149.jpg', 1, '2025-10-05 14:27:30', '2025-11-19 22:22:08', '男');

-- ----------------------------
-- Table structure for user_address
-- ----------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `receiver` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '收货人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '省',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '市',
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '区/县',
  `detail` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT 0 COMMENT '是否默认 0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_default`(`user_id` ASC, `is_default` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收货地址' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_address
-- ----------------------------
INSERT INTO `user_address` VALUES (1, 1, '测试 ', '13123456789', 'bj', 'bj', 'bj', 'bj', 1, '2025-10-15 12:00:49', '2025-10-15 12:00:49');

SET FOREIGN_KEY_CHECKS = 1;
