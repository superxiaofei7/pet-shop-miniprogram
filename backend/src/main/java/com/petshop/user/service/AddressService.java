package com.petshop.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.common.exception.BusinessException;
import com.petshop.user.dto.AddressRequest;
import com.petshop.user.entity.Address;
import com.petshop.user.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressMapper addressMapper;

    public List<Address> list(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getId));
    }

    @Transactional
    public Address create(Long userId, AddressRequest request) {
        Address address = new Address();
        copy(address, request);
        address.setUserId(userId);
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefault(userId);
        }
        addressMapper.insert(address);
        return address;
    }

    @Transactional
    public Address update(Long userId, Long id, AddressRequest request) {
        Address address = getOwned(userId, id);
        copy(address, request);
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefault(userId);
        }
        addressMapper.updateById(address);
        return address;
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Address address = getOwned(userId, id);
        addressMapper.deleteById(address.getId());
    }

    public Address getOwned(Long userId, Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }
        return address;
    }

    private void copy(Address address, AddressRequest request) {
        address.setReceiver(request.getReceiver());
        address.setPhone(request.getPhone());
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setDetail(request.getDetail());
        address.setIsDefault(request.getIsDefault() == null ? 0 : request.getIsDefault());
    }

    private void clearDefault(Long userId) {
        List<Address> addresses = addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId).eq(Address::getIsDefault, 1));
        addresses.forEach(a -> {
            a.setIsDefault(0);
            addressMapper.updateById(a);
        });
    }
}
