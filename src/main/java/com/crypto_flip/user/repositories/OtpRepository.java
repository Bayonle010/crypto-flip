package com.crypto_flip.user.repositories;

import com.crypto_flip.user.entity.Otp;
import com.crypto_flip.user.enums.OtpEvent;
import com.crypto_flip.user.enums.UserType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    Otp findByOtpMediumAndOtpEventAndUserType(String otp, OtpEvent event, UserType userType);
    Otp findByToken(String token);
}
