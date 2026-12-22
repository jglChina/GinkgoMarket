package uestc.ginkgomarket.service;

import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.AdminUserQueryDTO;
import uestc.ginkgomarket.dto.LoginDTO;
import uestc.ginkgomarket.dto.RegisterDTO;
import uestc.ginkgomarket.vo.AdminUserVO;
import uestc.ginkgomarket.vo.LoginVO;

public interface UserService {

    void register(RegisterDTO dto);

    /** 用户登录，成功返回 token + 用户信息 */
    LoginVO login(LoginDTO dto);

    /** 管理端：用户分页列表（关键词 + 状态筛选） */
    PageResult<AdminUserVO> adminList(AdminUserQueryDTO dto);

    /** 管理端：启用/禁用用户（status：1-正常 0-禁用） */
    void updateStatus(Long userId, Integer status);

    /** 修改当前登录用户的头像 */
    void updateAvatar(String avatar);
}