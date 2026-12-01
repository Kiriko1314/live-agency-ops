package org.dromara.business.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 画像维度刷新。
 *
 * <p>背景：t_profile.dim_rectify（整改时效）与 dim_overturn（复核推翻）此前只在建档时写死 100，
 * 全系统没有任何业务动作更新它们，但主播画像雷达图、画像列表和「稳健运营」徽章都在读这两个值——
 * 等于在展示一个恒真的度量（徽章对每个主播都亮）。
 *
 * <p>口径的唯一来源是数据库视图 {@code v_profile_dims}（定义见 sql/stageAB_profile_dims.sql）。
 * 本类只负责「业务动作发生后，把该主播的两维刷成视图算出来的值」，不在 Java 里再算一遍，
 * 避免 SQL 与 Java 两处公式漂移。
 *
 * <p>刷新失败不阻断业务动作本身（派生数值可由下一次动作或全量回填纠正），但必须留日志，
 * 不能静默吞掉——否则度量悄悄失真没人知道。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileDimService {

    private final JdbcTemplate jdbc;

    /**
     * 按主播ID重算两维。主播没有画像行时更新影响 0 行，属正常（画像由建档流程创建）。
     */
    public void recalc(Long anchorId) {
        if (anchorId == null) {
            return;
        }
        try {
            jdbc.update("""
                update t_profile p
                join v_profile_dims d on d.anchor_id = p.anchor_id
                set p.dim_rectify  = d.dim_rectify,
                    p.dim_overturn = d.dim_overturn,
                    p.updated_at   = now()
                where p.anchor_id = ?
                """, anchorId);
        } catch (Exception e) {
            log.warn("画像维度刷新失败 anchorId={} 原因={}", anchorId, e.getMessage());
        }
    }

    /**
     * 按整改任务ID找到责任主播再刷新（整改页只有 rectifyId，没有主播ID）。
     */
    public void recalcByRectify(Long rectifyId) {
        if (rectifyId == null) {
            return;
        }
        try {
            Long anchorId = jdbc.queryForObject(
                "select owner_id from t_rectify where rectify_id = ?", Long.class, rectifyId);
            recalc(anchorId);
        } catch (Exception e) {
            log.warn("按整改任务刷新画像维度失败 rectifyId={} 原因={}", rectifyId, e.getMessage());
        }
    }

    /**
     * 结项时间写入：只有真正结项（已完成/已销项）才有时间戳，退回整改中必须清空。
     * 清空必须用显式 set null——MyBatis-Plus 的 updateById 会忽略 null 字段，清不掉。
     */
    public void stampDoneAt(Long rectifyId, boolean closed) {
        if (rectifyId == null) {
            return;
        }
        jdbc.update("update t_rectify set done_at = ? where rectify_id = ?", closed ? new Date() : null, rectifyId);
    }
}
