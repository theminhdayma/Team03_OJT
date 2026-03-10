package com.ra.base_spring_boot.config;

import com.ra.base_spring_boot.model.Booking;
import com.ra.base_spring_boot.model.BookingSeat;
import com.ra.base_spring_boot.model.Payment;
import com.ra.base_spring_boot.model.constants.PaymentStatus;
import com.ra.base_spring_boot.model.constants.StatusSeat;
import com.ra.base_spring_boot.repository.IBookingSeatRepository;
import com.ra.base_spring_boot.repository.IPaymentRepository;
import com.ra.base_spring_boot.services.impl.ShowTimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SchedulerConfig  {

    private final ShowTimeService showTimeService;
    private final IPaymentRepository paymentRepository;
    private final IBookingSeatRepository bookingSeatRepository;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void autoDeleteExpiredShowTime() {
        showTimeService.deleteExpiredShowTimes();
    }

    @Scheduled(fixedRate = 60000)
    public void autoCancelUnpaidBookings() {
        LocalDateTime expiredTime = LocalDateTime.now().minusMinutes(2);
        List<Payment> payments = paymentRepository.findByPaymentStatusAndCreatedAtBefore(expiredTime);
        for (Payment payment : payments) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            Booking booking = payment.getBooking();
            List<BookingSeat> bookingSeats = bookingSeatRepository.findByBooking(booking);
            for (BookingSeat bs : bookingSeats) {
                bs.setStatusSeat(StatusSeat.AVAILABLE);
                bookingSeatRepository.save(bs);
            }
        }
    }
}
