package com.example.customerservice.config;

import com.example.customerservice.entity.Customer;
import com.example.customerservice.entity.CustomerAddress;
import com.example.customerservice.repository.CustomerAddressRepository;
import com.example.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedCustomerData(
            CustomerRepository customerRepository,
            CustomerAddressRepository addressRepository) {
        return args -> {
            if (customerRepository.count() > 0) {
                return;
            }

            Customer c1 = createCustomer("Nguyễn Văn An", "0901234561", "an.nguyen@gmail.com", "ACTIVE");
            Customer c2 = createCustomer("Trần Thị Bình", "0901234562", "binh.tran@gmail.com", "ACTIVE");
            Customer c3 = createCustomer("Lê Hoàng Cường", "0901234563", "cuong.le@gmail.com", "ACTIVE");
            Customer c4 = createCustomer("Phạm Minh Dung", "0901234564", "dung.pham@gmail.com", "ACTIVE");
            Customer c5 = createCustomer("Võ Quốc Em", "0901234565", "em.vo@gmail.com", "ACTIVE");
            Customer c6 = createCustomer("Đặng Thảo Phương", "0901234566", "phuong.dang@gmail.com", "INACTIVE");

            List<Customer> savedCustomers = customerRepository.saveAll(List.of(c1, c2, c3, c4, c5, c6));

            addressRepository.saveAll(List.of(
                    createAddress(savedCustomers.get(0), "Kho chính", "Nguyễn Văn An", "0901234561", "12 Nguyễn Huệ", "Phường Bến Nghé", "Quận 1", "TP. Hồ Chí Minh", true),
                    createAddress(savedCustomers.get(0), "Nhà riêng", "Nguyễn Văn An", "0901234561", "45 Lê Lợi", "Phường Bến Thành", "Quận 1", "TP. Hồ Chí Minh", false),
                    createAddress(savedCustomers.get(1), "Cửa hàng Q3", "Trần Thị Bình", "0901234562", "128 Võ Văn Tần", "Phường 6", "Quận 3", "TP. Hồ Chí Minh", true),
                    createAddress(savedCustomers.get(2), "Văn phòng", "Lê Hoàng Cường", "0901234563", "88 Trần Duy Hưng", "Phường Trung Hòa", "Quận Cầu Giấy", "Hà Nội", true),
                    createAddress(savedCustomers.get(3), "Kho hàng", "Phạm Minh Dung", "0901234564", "210 Điện Biên Phủ", "Phường Chính Gián", "Quận Thanh Khê", "Đà Nẵng", true),
                    createAddress(savedCustomers.get(4), "Chi nhánh Thủ Đức", "Võ Quốc Em", "0901234565", "15 Võ Văn Ngân", "Phường Linh Chiểu", "TP. Thủ Đức", "TP. Hồ Chí Minh", true),
                    createAddress(savedCustomers.get(5), "Địa chỉ cũ", "Đặng Thảo Phương", "0901234566", "99 Hai Bà Trưng", "Phường Đa Kao", "Quận 1", "TP. Hồ Chí Minh", true)
            ));
        };
    }

    private Customer createCustomer(String fullName, String phone, String email, String status) {
        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setStatus(status);
        return customer;
    }

    private CustomerAddress createAddress(
            Customer customer,
            String label,
            String recipientName,
            String recipientPhone,
            String streetAddress,
            String ward,
            String district,
            String city,
            boolean isDefault) {
        CustomerAddress address = new CustomerAddress();
        address.setCustomer(customer);
        address.setLabel(label);
        address.setRecipientName(recipientName);
        address.setRecipientPhone(recipientPhone);
        address.setStreetAddress(streetAddress);
        address.setWard(ward);
        address.setDistrict(district);
        address.setCity(city);
        address.setIsDefault(isDefault);
        return address;
    }
}
