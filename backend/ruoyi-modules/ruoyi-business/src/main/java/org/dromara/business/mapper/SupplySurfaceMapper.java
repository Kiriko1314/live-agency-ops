package org.dromara.business.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 产品面扩容 B4：选品中心 / 结算中心 聚合查询（只读）
 *
 * @author zhaohaibo
 * @date 2026-11-16
 */
public interface SupplySurfaceMapper {

    @Select("""
        select p.id, p.product_name as productName, p.category, p.price, p.cost,
               p.commission_rate as commissionRate, p.stock, p.supplier,
               p.risk_level as riskLevel, p.status,
               (select count(*) from t_selection_plan sp where sp.product_id = p.id) as planCount
        from t_product p
        order by p.id
        """)
    List<Map<String, Object>> selectProducts();

    @Select("""
        select sp.id, sp.session_id as sessionId, sp.product_id as productId, sp.seq,
               sp.slot_minutes as slotMinutes, sp.script_text as scriptText, sp.status,
               p.product_name as productName, p.category, p.price, p.cost,
               p.commission_rate as commissionRate, p.stock, p.supplier, p.risk_level as riskLevel
        from t_selection_plan sp
        join t_product p on p.id = sp.product_id
        where sp.session_id = #{id}
        order by sp.seq
        """)
    List<Map<String, Object>> selectPlanFull(@Param("id") Long sessionId);

    @Select("""
        select s.id, s.order_id as orderId, s.anchor_id as anchorId,
               s.settle_amount as settleAmount, s.platform_fee as platformFee,
               s.anchor_share as anchorShare, s.cost, s.gross_profit as grossProfit,
               s.status, s.due_date as dueDate, s.settled_at as settledAt, s.created_at as createdAt,
               o.order_no as orderNo, o.amount as orderAmount, c.client_name as clientName,
               a.name as anchorName, a.level as anchorLevel
        from t_settlement s
        left join t_order o on o.order_id = s.order_id
        left join t_client c on c.client_id = o.client_id
        left join t_anchor a on a.anchor_id = s.anchor_id
        order by s.due_date
        """)
    List<Map<String, Object>> selectSettlements();

    @Select("""
        select status, count(*) as cnt, sum(settle_amount) as amount, sum(gross_profit) as gross
        from t_settlement
        group by status
        """)
    List<Map<String, Object>> selectSettlementSummary();

    @Select("""
        select o.order_id as orderId, o.order_no as orderNo, o.amount, o.cost, o.status,
               c.client_name as clientName, sc.anchor_id as anchorId, a.name as anchorName, a.level as anchorLevel
        from t_order o
        left join t_client c on c.client_id = o.client_id
        left join (select order_id, min(anchor_id) as anchor_id from t_schedule where deleted = 0 group by order_id) sc on sc.order_id = o.order_id
        left join t_anchor a on a.anchor_id = sc.anchor_id
        where o.deleted = 0 and o.status in ('已完播', '已排期', '进行中')
          and not exists (select 1 from t_settlement s where s.order_id = o.order_id)
        order by o.order_id
        """)
    List<Map<String, Object>> selectOrdersWithoutSettlement();
}