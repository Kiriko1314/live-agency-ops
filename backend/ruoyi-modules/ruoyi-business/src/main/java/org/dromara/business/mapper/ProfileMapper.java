package org.dromara.business.mapper;

import org.dromara.business.domain.Profile;
import org.dromara.business.domain.vo.ProfileVo;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

/**
 * 主播合规画像(派生,由t_score_detail汇总)Mapper接口
 *
 * @author zhaohaibo
 * @date 2026-11-06
 */
public interface ProfileMapper extends BaseMapperPlus<Profile, ProfileVo> {

}
