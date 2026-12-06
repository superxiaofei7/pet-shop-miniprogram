package com.petshop.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.common.exception.BusinessException;
import com.petshop.service.dto.AppointmentRequest;
import com.petshop.service.dto.ServiceDetailVO;
import com.petshop.service.entity.Appointment;
import com.petshop.service.entity.ServiceItem;
import com.petshop.service.entity.Staff;
import com.petshop.service.entity.Store;
import com.petshop.service.mapper.AppointmentMapper;
import com.petshop.service.mapper.ServiceItemMapper;
import com.petshop.service.mapper.StaffMapper;
import com.petshop.service.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 门店服务与预约。
 */
@Service
@RequiredArgsConstructor
public class StoreService {

    private static final List<String> BASE_SLOTS = List.of(
            "09:00-10:00", "10:00-11:00", "11:00-12:00",
            "13:00-14:00", "14:00-15:00", "15:00-16:00",
            "16:00-17:00", "17:00-18:00", "18:00-19:00", "19:00-20:00");

    private final ServiceItemMapper serviceItemMapper;
    private final StoreMapper storeMapper;
    private final StaffMapper staffMapper;
    private final AppointmentMapper appointmentMapper;

    public List<ServiceItem> list(String category) {
        return serviceItemMapper.selectList(new LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getStatus, 1)
                .eq(StringUtils.hasText(category), ServiceItem::getCategory, category)
                .orderByAsc(ServiceItem::getCategory)
                .orderByDesc(ServiceItem::getSales));
    }

    public ServiceDetailVO detail(Long id) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item == null || item.getStatus() != 1) {
            throw new BusinessException("服务项目不存在");
        }
        ServiceDetailVO vo = new ServiceDetailVO();
        vo.setService(item);
        Store store = item.getStoreId() == null ? null : storeMapper.selectById(item.getStoreId());
        vo.setStore(store);
        vo.setStaff(staffMapper.selectList(new LambdaQueryWrapper<Staff>()
                .eq(Staff::getStatus, 1)
                .eq(store != null, Staff::getStoreId, store == null ? null : store.getId())));
        vo.setTimeSlots(BASE_SLOTS);
        return vo;
    }

    public List<Store> stores() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1).orderByAsc(Store::getId));
    }

    public List<Staff> staff(Long storeId) {
        return staffMapper.selectList(new LambdaQueryWrapper<Staff>()
                .eq(Staff::getStatus, 1)
                .eq(storeId != null, Staff::getStoreId, storeId)
                .orderByAsc(Staff::getId));
    }

    public List<Map<String, Object>> slots(Long serviceId, LocalDate date, Long storeId) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (date == null) {
            date = LocalDate.now();
        }
        List<Appointment> booked = appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getServiceId, serviceId)
                .eq(Appointment::getAppointDate, date)
                .eq(storeId != null, Appointment::getStoreId, storeId)
                .in(Appointment::getStatus, 0, 1));
        boolean today = date.equals(LocalDate.now());
        LocalTime now = LocalTime.now();
        for (String slot : BASE_SLOTS) {
            boolean available = true;
            if (date.isBefore(LocalDate.now())) {
                available = false;
            }
            if (today) {
                LocalTime start = LocalTime.parse(slot.substring(0, 5));
                if (start.isBefore(now)) {
                    available = false;
                }
            }
            if (available) {
                for (Appointment appointment : booked) {
                    if (slot.equals(appointment.getTimeSlot())) {
                        available = false;
                        break;
                    }
                }
            }
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("time", slot);
            map.put("available", available);
            result.add(map);
        }
        return result;
    }

    @Transactional
    public Appointment create(Long userId, AppointmentRequest request) {
        ServiceItem item = serviceItemMapper.selectById(request.getServiceId());
        if (item == null || item.getStatus() != 1) {
            throw new BusinessException("服务项目不存在或已下架");
        }
        Store store = storeMapper.selectById(request.getStoreId());
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("门店不存在或已停业");
        }
        if (request.getStaffId() != null) {
            Staff staff = staffMapper.selectById(request.getStaffId());
            if (staff == null || staff.getStatus() == null || staff.getStatus() != 1
                    || !request.getStoreId().equals(staff.getStoreId())) {
                throw new BusinessException("服务人员不存在或不属于所选门店");
            }
        }
        if (request.getAppointDate().isBefore(LocalDate.now())) {
            throw new BusinessException("预约日期不能早于今天");
        }
        if (!BASE_SLOTS.contains(request.getTimeSlot())) {
            throw new BusinessException("预约时段无效");
        }
        Long conflict = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getAppointDate, request.getAppointDate())
                .eq(Appointment::getTimeSlot, request.getTimeSlot())
                .eq(Appointment::getStoreId, request.getStoreId())
                .eq(request.getStaffId() != null, Appointment::getStaffId, request.getStaffId())
                .in(Appointment::getStatus, 0, 1));
        if (conflict != null && conflict > 0) {
            throw new BusinessException("该时段已被预约，请选择其他时段");
        }
        Appointment appointment = new Appointment();
        appointment.setAppointmentNo("AP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 3).toUpperCase());
        appointment.setUserId(userId);
        appointment.setServiceId(item.getId());
        appointment.setStoreId(request.getStoreId());
        appointment.setStaffId(request.getStaffId());
        appointment.setAppointDate(request.getAppointDate());
        appointment.setTimeSlot(request.getTimeSlot());
        appointment.setPetName(request.getPetName());
        appointment.setPetType(request.getPetType());
        appointment.setContactName(request.getContactName());
        appointment.setContactPhone(request.getContactPhone());
        appointment.setAmount(item.getPrice());
        appointment.setStatus(0);
        appointment.setRemark(request.getRemark());
        appointmentMapper.insert(appointment);
        return fill(appointment);
    }

    public List<Appointment> list(Long userId) {
        List<Appointment> list = appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, userId)
                .orderByDesc(Appointment::getCreateTime));
        list.forEach(this::fill);
        return list;
    }

    public List<Appointment> adminList(Integer status) {
        List<Appointment> list = appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(status != null && status >= 0, Appointment::getStatus, status)
                .orderByDesc(Appointment::getCreateTime));
        list.forEach(this::fill);
        return list;
    }

    public List<Appointment> merchantList(Long storeId, Integer status) {
        List<Appointment> list = appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getStoreId, storeId)
                .eq(status != null && status >= 0, Appointment::getStatus, status)
                .orderByDesc(Appointment::getCreateTime));
        list.forEach(this::fill);
        return list;
    }

    @Transactional
    public void cancel(Long userId, Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null || !appointment.getUserId().equals(userId)) {
            throw new BusinessException("预约记录不存在");
        }
        if (appointment.getStatus() == 2 || appointment.getStatus() == 3) {
            throw new BusinessException("当前预约不可取消");
        }
        appointment.setStatus(3);
        appointmentMapper.updateById(appointment);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        if (status == null || status < 0 || status > 3) {
            throw new BusinessException("预约状态无效");
        }
        appointment.setStatus(status);
        appointmentMapper.updateById(appointment);
    }

    @Transactional
    public void updateMerchantStatus(Long storeId, Long id, Integer status) {
        Appointment appointment = appointmentMapper.selectOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getId, id)
                .eq(Appointment::getStoreId, storeId));
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        if (status == null || status < 0 || status > 3) {
            throw new BusinessException("预约状态无效");
        }
        boolean allowed = (appointment.getStatus() == 0 && (status == 1 || status == 3))
                || (appointment.getStatus() == 1 && (status == 2 || status == 3));
        if (!allowed) {
            throw new BusinessException("当前预约状态不允许执行此操作");
        }
        appointment.setStatus(status);
        appointmentMapper.updateById(appointment);
    }

    private Appointment fill(Appointment appointment) {
        ServiceItem item = serviceItemMapper.selectById(appointment.getServiceId());
        if (item != null) {
            appointment.setServiceName(item.getName());
            appointment.setServiceImage(item.getImage());
        }
        Store store = appointment.getStoreId() == null ? null : storeMapper.selectById(appointment.getStoreId());
        if (store != null) {
            appointment.setStoreName(store.getName());
        }
        Staff staff = appointment.getStaffId() == null ? null : staffMapper.selectById(appointment.getStaffId());
        if (staff != null) {
            appointment.setStaffName(staff.getName());
        }
        return appointment;
    }
}
