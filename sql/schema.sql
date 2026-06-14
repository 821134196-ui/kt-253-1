-- =============================================
-- 渔船出海申报与监管系统 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS fishery_supervision DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fishery_supervision;

-- =============================================
-- 1. 船舶船员档案模块
-- =============================================

DROP TABLE IF EXISTS t_fishing_vessel;
CREATE TABLE t_fishing_vessel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    vessel_no VARCHAR(64) NOT NULL COMMENT '渔船编号',
    vessel_name VARCHAR(128) NOT NULL COMMENT '渔船名称',
    mmsi VARCHAR(32) COMMENT 'MMSI',
    imo_no VARCHAR(32) COMMENT 'IMO编号',
    call_sign VARCHAR(32) COMMENT '呼号',
    vessel_type INT COMMENT '船舶类型',
    length DECIMAL(10,2) COMMENT '船长(米)',
    width DECIMAL(10,2) COMMENT '船宽(米)',
    depth DECIMAL(10,2) COMMENT '型深(米)',
    gross_tonnage DECIMAL(10,2) COMMENT '总吨',
    net_tonnage DECIMAL(10,2) COMMENT '净吨',
    power INT COMMENT '功率(千瓦)',
    hull_material VARCHAR(64) COMMENT '船体材质',
    build_date DATE COMMENT '建造日期',
    build_place VARCHAR(128) COMMENT '建造地',
    home_port VARCHAR(128) COMMENT '船籍港',
    owner_name VARCHAR(64) COMMENT '所有人姓名',
    owner_id_card VARCHAR(32) COMMENT '所有人身份证',
    owner_phone VARCHAR(32) COMMENT '所有人电话',
    operator_name VARCHAR(64) COMMENT '经营人姓名',
    operator_id_card VARCHAR(32) COMMENT '经营人身份证',
    operator_phone VARCHAR(32) COMMENT '经营人电话',
    crew_capacity INT COMMENT '核定载员人数',
    beidou_terminal_no VARCHAR(64) COMMENT '北斗终端号',
    ais_terminal_no VARCHAR(64) COMMENT 'AIS终端号',
    credit_score INT DEFAULT 100 COMMENT '信用分',
    status INT DEFAULT 1 COMMENT '状态',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_vessel_no (vessel_no),
    KEY idx_mmsi (mmsi)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渔船档案表';

DROP TABLE IF EXISTS t_crew_member;
CREATE TABLE t_crew_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    crew_no VARCHAR(64) NOT NULL COMMENT '船员编号',
    name VARCHAR(64) NOT NULL COMMENT '姓名',
    id_card VARCHAR(32) NOT NULL COMMENT '身份证号',
    gender VARCHAR(8) COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(32) COMMENT '联系电话',
    nationality VARCHAR(32) COMMENT '国籍',
    address VARCHAR(256) COMMENT '住址',
    position VARCHAR(64) COMMENT '职务',
    position_level INT COMMENT '职务等级',
    years_of_service INT COMMENT '服务年限',
    vessel_no VARCHAR(64) COMMENT '所属渔船编号',
    status INT DEFAULT 1 COMMENT '状态',
    photo_url VARCHAR(256) COMMENT '照片URL',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_id_card (id_card),
    KEY idx_vessel_no (vessel_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='船员档案表';

DROP TABLE IF EXISTS t_vessel_certificate;
CREATE TABLE t_vessel_certificate (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    vessel_id BIGINT COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    crew_id BIGINT COMMENT '船员ID',
    cert_type INT NOT NULL COMMENT '证书类型:1捕捞许可2检验3保险4航行5电台6船员证',
    cert_no VARCHAR(128) NOT NULL COMMENT '证书编号',
    cert_name VARCHAR(128) COMMENT '证书名称',
    issuing_authority VARCHAR(128) COMMENT '发证机关',
    issue_date DATE COMMENT '发证日期',
    expiry_date DATE COMMENT '到期日期',
    status INT DEFAULT 1 COMMENT '状态:1有效2过期3吊销4暂停',
    cert_file_url VARCHAR(256) COMMENT '证书文件URL',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_vessel_id (vessel_id),
    KEY idx_crew_id (crew_id),
    KEY idx_cert_type (cert_type),
    KEY idx_expiry_date (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='船舶证书表';

DROP TABLE IF EXISTS t_blacklist;
CREATE TABLE t_blacklist (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    black_type INT NOT NULL COMMENT '黑名单类型:1渔船2船员',
    target_id BIGINT NOT NULL COMMENT '目标ID',
    target_no VARCHAR(64) COMMENT '目标编号',
    target_name VARCHAR(128) COMMENT '目标名称',
    reason VARCHAR(512) COMMENT '列入原因',
    effective_time DATETIME COMMENT '生效时间',
    expire_time DATETIME COMMENT '到期时间',
    status INT DEFAULT 1 COMMENT '状态:1生效2已移除',
    operator_name VARCHAR(64) COMMENT '操作人',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_target (black_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='黑名单表';

-- =============================================
-- 2. 出海申报审批模块
-- =============================================

DROP TABLE IF EXISTS t_voyage_declaration;
CREATE TABLE t_voyage_declaration (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    voyage_no VARCHAR(64) NOT NULL COMMENT '航次编号',
    vessel_id BIGINT NOT NULL COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    vessel_name VARCHAR(128) COMMENT '渔船名称',
    plan_depart_time DATETIME COMMENT '计划出海时间',
    plan_return_time DATETIME COMMENT '计划回港时间',
    target_sea_area VARCHAR(256) COMMENT '目的海域',
    target_sea_area_code VARCHAR(64) COMMENT '目的海域编码',
    work_type INT COMMENT '作业类型',
    fishing_gear VARCHAR(128) COMMENT '渔具类型',
    plan_crew_count INT COMMENT '计划随船人数',
    crew_ids VARCHAR(1024) COMMENT '随船船员ID列表',
    applicant VARCHAR(64) COMMENT '申报人',
    applicant_phone VARCHAR(32) COMMENT '申报人电话',
    status INT NOT NULL COMMENT '航次状态',
    approver VARCHAR(64) COMMENT '审批人',
    approve_time DATETIME COMMENT '审批时间',
    approve_comment VARCHAR(512) COMMENT '审批意见',
    actual_depart_time DATETIME COMMENT '实际出海时间',
    actual_return_time DATETIME COMMENT '实际回港时间',
    return_port VARCHAR(128) COMMENT '回港港口',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_voyage_no (voyage_no),
    KEY idx_vessel_id (vessel_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航次出海申报表';

DROP TABLE IF EXISTS t_voyage_crew;
CREATE TABLE t_voyage_crew (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    voyage_id BIGINT NOT NULL COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    crew_id BIGINT NOT NULL COMMENT '船员ID',
    crew_no VARCHAR(64) COMMENT '船员编号',
    crew_name VARCHAR(64) COMMENT '船员姓名',
    position VARCHAR(64) COMMENT '职务',
    id_card VARCHAR(32) COMMENT '身份证号',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_voyage_id (voyage_id),
    KEY idx_crew_id (crew_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航次随船船员表';

DROP TABLE IF EXISTS t_voyage_approval_log;
CREATE TABLE t_voyage_approval_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    voyage_id BIGINT NOT NULL COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    from_status INT COMMENT '原状态',
    to_status INT COMMENT '新状态',
    event VARCHAR(64) COMMENT '触发事件',
    operator VARCHAR(64) COMMENT '操作人',
    operate_time DATETIME COMMENT '操作时间',
    comment VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_voyage_id (voyage_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航次审批日志表';

-- =============================================
-- 3. 在海监控模块
-- =============================================

DROP TABLE IF EXISTS t_vessel_position;
CREATE TABLE t_vessel_position (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    voyage_id BIGINT COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    vessel_id BIGINT NOT NULL COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    vessel_name VARCHAR(128) COMMENT '渔船名称',
    longitude DECIMAL(12,8) NOT NULL COMMENT '经度',
    latitude DECIMAL(12,8) NOT NULL COMMENT '纬度',
    speed DECIMAL(10,2) COMMENT '航速(节)',
    heading DECIMAL(10,2) COMMENT '航向(度)',
    source INT COMMENT '位置来源:1北斗2AIS',
    source_terminal_no VARCHAR(64) COMMENT '终端编号',
    report_time DATETIME COMMENT '上报时间',
    sea_area VARCHAR(128) COMMENT '所在海域',
    sea_area_code VARCHAR(64) COMMENT '所在海域编码',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_vessel_id (vessel_id),
    KEY idx_voyage_id (voyage_id),
    KEY idx_report_time (report_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渔船位置表';

DROP TABLE IF EXISTS t_sensitive_sea_area;
CREATE TABLE t_sensitive_sea_area (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    area_code VARCHAR(64) NOT NULL COMMENT '海域编码',
    area_name VARCHAR(128) NOT NULL COMMENT '海域名称',
    area_type INT COMMENT '类型:1禁渔区2限制区3军事区4国界线',
    boundary_points TEXT COMMENT '边界点集合(经度,纬度;...)',
    center_longitude DECIMAL(12,8) COMMENT '圆心经度',
    center_latitude DECIMAL(12,8) COMMENT '圆心纬度',
    radius DECIMAL(12,4) COMMENT '半径(公里)',
    description VARCHAR(512) COMMENT '描述',
    severity_level INT COMMENT '严重等级',
    status INT DEFAULT 1 COMMENT '状态:1启用0禁用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_area_code (area_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感海域表';

DROP TABLE IF EXISTS t_border_alert;
CREATE TABLE t_border_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    voyage_id BIGINT COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    vessel_id BIGINT NOT NULL COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    vessel_name VARCHAR(128) COMMENT '渔船名称',
    alert_type INT COMMENT '告警类型:1禁渔区2限制区3军事区4越界',
    sensitive_area_id BIGINT COMMENT '敏感海域ID',
    sensitive_area_name VARCHAR(128) COMMENT '敏感海域名称',
    sensitive_area_code VARCHAR(64) COMMENT '敏感海域编码',
    alert_longitude DECIMAL(12,8) COMMENT '告警经度',
    alert_latitude DECIMAL(12,8) COMMENT '告警纬度',
    alert_time DATETIME COMMENT '告警时间',
    speed DECIMAL(10,2) COMMENT '航速',
    heading DECIMAL(10,2) COMMENT '航向',
    status INT DEFAULT 1 COMMENT '状态:1待处理2已确认3已处理4误报',
    handler VARCHAR(64) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    handle_remark VARCHAR(512) COMMENT '处理备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_vessel_id (vessel_id),
    KEY idx_status (status),
    KEY idx_alert_time (alert_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='越界告警表';

DROP TABLE IF EXISTS t_sos_signal;
CREATE TABLE t_sos_signal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    voyage_id BIGINT COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    vessel_id BIGINT NOT NULL COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    vessel_name VARCHAR(128) COMMENT '渔船名称',
    signal_type INT COMMENT '信号类型:1手动2自动',
    longitude DECIMAL(12,8) COMMENT '经度',
    latitude DECIMAL(12,8) COMMENT '纬度',
    signal_time DATETIME COMMENT '求救时间',
    sos_terminal_no VARCHAR(64) COMMENT '求救终端号',
    description VARCHAR(512) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态:1待响应2响应中3救援中4已解决5误报',
    responder VARCHAR(64) COMMENT '响应人',
    respond_time DATETIME COMMENT '响应时间',
    respond_content VARCHAR(512) COMMENT '响应内容',
    resolve_time DATETIME COMMENT '解决时间',
    resolve_remark VARCHAR(512) COMMENT '解决备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_vessel_id (vessel_id),
    KEY idx_status (status),
    KEY idx_signal_time (signal_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SOS求救信号表';

-- =============================================
-- 4. 回港渔获模块
-- =============================================

DROP TABLE IF EXISTS t_port_return_registration;
CREATE TABLE t_port_return_registration (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    registration_no VARCHAR(64) NOT NULL COMMENT '回港登记编号',
    voyage_id BIGINT NOT NULL COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    vessel_id BIGINT NOT NULL COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    vessel_name VARCHAR(128) COMMENT '渔船名称',
    return_port VARCHAR(128) COMMENT '回港港口',
    return_time DATETIME COMMENT '回港时间',
    actual_depart_time DATETIME COMMENT '实际出海时间',
    actual_crew_count INT COMMENT '实际随船人数',
    total_catch_weight DECIMAL(12,2) COMMENT '总渔获量(公斤)',
    catch_species_count INT COMMENT '渔获品类数',
    idempotent_key VARCHAR(256) COMMENT '幂等键',
    status INT DEFAULT 1 COMMENT '状态:1草稿2已提交3已核实4已完成',
    verifier VARCHAR(64) COMMENT '核实人',
    verify_time DATETIME COMMENT '核实时间',
    verify_comment VARCHAR(512) COMMENT '核实意见',
    operator VARCHAR(64) COMMENT '操作人',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_registration_no (registration_no),
    UNIQUE KEY uk_idempotent_key (idempotent_key),
    KEY idx_voyage_id (voyage_id),
    KEY idx_vessel_id (vessel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回港登记表';

DROP TABLE IF EXISTS t_catch_record;
CREATE TABLE t_catch_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    registration_id BIGINT COMMENT '回港登记ID',
    registration_no VARCHAR(64) COMMENT '回港登记编号',
    voyage_id BIGINT NOT NULL COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    vessel_id BIGINT COMMENT '渔船ID',
    vessel_no VARCHAR(64) COMMENT '渔船编号',
    fish_type VARCHAR(128) COMMENT '渔获品类',
    fish_type_code VARCHAR(64) COMMENT '渔获品类编码',
    weight DECIMAL(12,2) COMMENT '重量(公斤)',
    unit_price DECIMAL(10,2) COMMENT '单价(元/公斤)',
    total_value DECIMAL(14,2) COMMENT '总价值(元)',
    fishing_sea_area VARCHAR(256) COMMENT '捕捞海域',
    fishing_sea_area_code VARCHAR(64) COMMENT '捕捞海域编码',
    source_legality INT COMMENT '来源合法性:1合法2存疑3非法',
    source_verify_comment VARCHAR(512) COMMENT '来源核实意见',
    idempotent_key VARCHAR(256) COMMENT '幂等键',
    status INT DEFAULT 1 COMMENT '状态:1待核实2已核实3已驳回',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_idempotent_key (idempotent_key),
    KEY idx_registration_id (registration_id),
    KEY idx_voyage_id (voyage_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渔获记录表';

DROP TABLE IF EXISTS t_illegal_fish_type;
CREATE TABLE t_illegal_fish_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    fish_type_code VARCHAR(64) COMMENT '渔品类编码',
    fish_type_name VARCHAR(128) NOT NULL COMMENT '渔品类名称',
    forbidden_reason VARCHAR(512) COMMENT '禁止原因',
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '到期日期',
    severity INT COMMENT '严重等级',
    status INT DEFAULT 1 COMMENT '状态',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='非法渔品类表';

-- =============================================
-- 5. 合规处置模块
-- =============================================

DROP TABLE IF EXISTS t_violation_record;
CREATE TABLE t_violation_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    violation_no VARCHAR(64) NOT NULL COMMENT '违规编号',
    target_type INT NOT NULL COMMENT '对象类型:1渔船2船员',
    target_id BIGINT NOT NULL COMMENT '对象ID',
    target_no VARCHAR(64) COMMENT '对象编号',
    target_name VARCHAR(128) COMMENT '对象名称',
    voyage_id BIGINT COMMENT '航次ID',
    voyage_no VARCHAR(64) COMMENT '航次编号',
    violation_type INT COMMENT '违规类型',
    violation_type_desc VARCHAR(256) COMMENT '违规类型描述',
    severity INT COMMENT '严重等级:1轻微2一般3严重4特别严重',
    description VARCHAR(1024) COMMENT '违规描述',
    violation_time DATETIME COMMENT '违规时间',
    violation_location VARCHAR(256) COMMENT '违规地点',
    longitude DECIMAL(12,8) COMMENT '违规经度',
    latitude DECIMAL(12,8) COMMENT '违规纬度',
    evidence VARCHAR(512) COMMENT '证据',
    reporter VARCHAR(64) COMMENT '举报人',
    status INT DEFAULT 1 COMMENT '状态:1待处理2已处罚3整改中4已完成5申诉中6已撤销',
    credit_deduction INT COMMENT '信用扣分',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_violation_no (violation_no),
    KEY idx_target (target_type, target_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规记录表';

DROP TABLE IF EXISTS t_penalty_decision;
CREATE TABLE t_penalty_decision (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    penalty_no VARCHAR(64) NOT NULL COMMENT '处罚编号',
    violation_id BIGINT NOT NULL COMMENT '违规ID',
    violation_no VARCHAR(64) COMMENT '违规编号',
    target_type INT COMMENT '对象类型',
    target_id BIGINT COMMENT '对象ID',
    target_no VARCHAR(64) COMMENT '对象编号',
    target_name VARCHAR(128) COMMENT '对象名称',
    penalty_type INT COMMENT '处罚类型:1警告2罚款3没收4暂停5吊销',
    penalty_type_desc VARCHAR(128) COMMENT '处罚类型描述',
    fine_amount DECIMAL(14,2) COMMENT '罚款金额',
    confiscated_items VARCHAR(512) COMMENT '没收物品',
    suspension_days INT COMMENT '暂停天数',
    effective_date DATETIME COMMENT '生效日期',
    expiry_date DATETIME COMMENT '到期日期',
    decision_content VARCHAR(1024) COMMENT '处罚决定内容',
    decision_maker VARCHAR(64) COMMENT '决定人',
    decision_time DATETIME COMMENT '决定时间',
    status INT DEFAULT 1 COMMENT '状态:1待生效2已生效3已申诉4已撤销5已执行',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_penalty_no (penalty_no),
    KEY idx_violation_id (violation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处罚决定表';

DROP TABLE IF EXISTS t_rectification_record;
CREATE TABLE t_rectification_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    violation_id BIGINT NOT NULL COMMENT '违规ID',
    violation_no VARCHAR(64) COMMENT '违规编号',
    penalty_id BIGINT COMMENT '处罚ID',
    penalty_no VARCHAR(64) COMMENT '处罚编号',
    target_type INT COMMENT '对象类型',
    target_id BIGINT COMMENT '对象ID',
    target_no VARCHAR(64) COMMENT '对象编号',
    target_name VARCHAR(128) COMMENT '对象名称',
    rectification_content VARCHAR(1024) COMMENT '整改内容',
    deadline DATETIME COMMENT '整改期限',
    submit_time DATETIME COMMENT '提交时间',
    submit_content VARCHAR(1024) COMMENT '提交内容',
    submit_evidence VARCHAR(512) COMMENT '提交证据',
    verifier VARCHAR(64) COMMENT '审核人',
    verify_time DATETIME COMMENT '审核时间',
    verify_comment VARCHAR(512) COMMENT '审核意见',
    status INT DEFAULT 1 COMMENT '状态:1待整改2整改中3已提交4已核实5已驳回',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_violation_id (violation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='整改记录表';

DROP TABLE IF EXISTS t_credit_record;
CREATE TABLE t_credit_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    target_type INT COMMENT '对象类型:1渔船2船员',
    target_id BIGINT COMMENT '对象ID',
    target_no VARCHAR(64) COMMENT '对象编号',
    target_name VARCHAR(128) COMMENT '对象名称',
    change_type INT COMMENT '变更类型:1扣分2奖励3恢复',
    score_change INT COMMENT '分数变更',
    score_before INT COMMENT '变更前分数',
    score_after INT COMMENT '变更后分数',
    related_violation_id BIGINT COMMENT '关联违规ID',
    related_violation_no VARCHAR(64) COMMENT '关联违规编号',
    reason VARCHAR(512) COMMENT '原因',
    operator VARCHAR(64) COMMENT '操作人',
    operate_time DATETIME COMMENT '操作时间',
    remark VARCHAR(512) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用变更记录表';
