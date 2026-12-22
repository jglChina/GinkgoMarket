package uestc.ginkgomarket.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.transaction.annotation.Transactional;
import uestc.ginkgomarket.common.BusinessException;
import uestc.ginkgomarket.common.PageResult;
import uestc.ginkgomarket.dto.AdminUserQueryDTO;
import uestc.ginkgomarket.dto.LoginDTO;
import uestc.ginkgomarket.dto.RegisterDTO;
import uestc.ginkgomarket.entity.User;
import uestc.ginkgomarket.mapper.UserMapper;
import uestc.ginkgomarket.service.UserService;
import uestc.ginkgomarket.util.JwtUtil;
import uestc.ginkgomarket.util.UserContext;
import uestc.ginkgomarket.vo.AdminUserVO;
import uestc.ginkgomarket.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BusinessException("用户名已被占用");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setNickname(StrUtil.isBlank(dto.getNickname()) ? dto.getUsername() : dto.getNickname());

        // 入库（其他字段由数据库默认值填充）
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        // 按用户名查用户（deleted=0 由 @TableLogic 自动加）
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );

        // 用户不存在 或 密码不对，返回同一句提示
        // 不要分别提示"用户不存在"/"密码错误"——那等于告诉攻击者哪些用户名是真实存在的
        // BCrypt.checkpw(明文, 数据库里的密文) 是解密比对，和注册时的 hashpw 配对使用
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 账号被管理员禁用则不允许登录
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 签发 token，并组装只包含安全字段的返回对象
        String token = jwtUtil.createToken(user.getId(), user.getRole());
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public PageResult<AdminUserVO> adminList(AdminUserQueryDTO dto) {
        int pn = (dto.getPageNum() == null || dto.getPageNum() < 1) ? 1 : dto.getPageNum();
        int ps = (dto.getPageSize() == null || dto.getPageSize() < 1) ? 10 : Math.min(dto.getPageSize(), 50);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(dto.getKeyword())) {
            // 用 and(...) 包一层括号：AND (username LIKE ? OR nickname LIKE ?)
            wrapper.and(w -> w.like(User::getUsername, dto.getKeyword())
                    .or()
                    .like(User::getNickname, dto.getKeyword()));
        }
        if (dto.getStatus() != null) {
            wrapper.eq(User::getStatus, dto.getStatus());
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = new Page<>(pn, ps);
        IPage<User> userPage = userMapper.selectPage(page, wrapper);

        // 转成 VO（不含 password）
        List<AdminUserVO> voList = userPage.getRecords().stream().map(user -> {
            AdminUserVO vo = new AdminUserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getEmail());
            vo.setRole(user.getRole());
            vo.setStatus(user.getStatus());
            vo.setCreditScore(user.getCreditScore());
            vo.setCreateTime(user.getCreateTime());
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(userPage.getTotal(), userPage.getCurrent(), userPage.getSize(), voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long userId, Integer status) {
        // 状态只允许 0（禁用）或 1（正常）
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法，只能为 0（禁用）或 1（正常）");
        }

        Long currentUserId = UserContext.getUserId();
        // 不能禁用自己，防止管理员把自己锁在系统外
        if (userId.equals(currentUserId) && status == 0) {
            throw new BusinessException("不能禁用当前登录的管理员账号");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 更新状态（@TableLogic 自动追加 deleted = 0）
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getStatus, status));
    }

    @Override
    public void updateAvatar(String avatar) {
        // 只允许使用上传接口返回的站内路径，防止填入任意外链或非法字符串
        if (StrUtil.isBlank(avatar) || !avatar.startsWith("/upload/")) {
            throw new BusinessException("头像地址不合法");
        }
        // 当前登录用户（拦截器已校验并存入 ThreadLocal）
        Long userId = UserContext.getUserId();
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getAvatar, avatar));
    }
}