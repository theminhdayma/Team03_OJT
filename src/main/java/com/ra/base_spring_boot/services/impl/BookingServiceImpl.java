package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.BookingDto;
import com.ra.base_spring_boot.dto.req.BookingFilterDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.*;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.model.constants.PaymentStatus;
import com.ra.base_spring_boot.model.constants.StatusSeat;
import com.ra.base_spring_boot.qrcodegen.QrCode;
import com.ra.base_spring_boot.repository.*;
import com.ra.base_spring_boot.security.principle.MyUserDetails;
import com.ra.base_spring_boot.services.IBookingService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements IBookingService {
    private final IBookingRepository bookingRepository;
    private final IShowTimeRepository showTimeRepository;
    private final ISeatRepository seatRepository;
    private final IBookingSeatRepository bookingSeatRepository;
    private final IPaymentRepository paymentRepository;
    private final IPaymentProviderRepository paymentProviderRepository;
    private final IDiscountRepository discountRepository;
    private final IUserRepository userRepository;
    private final ITicketPriceRepository ticketPriceRepository;
    private final JavaMailSender mailSender;
    private final IRewardCodeRepository rewardCodeRepository;


    @Override
    public Page<Booking> getBookings(int page, String sort, String dir, BookingFilterDTO filter) {
        Pageable pageable = PageRequest.of(page - 1, 5,
                Sort.by(dir.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort));

        if (filter != null && filter.getMethod() != null && !filter.getMethod().trim().isEmpty()) {
            try {
                switch (filter.getMethod()) {
                    case "totalSeat":
                        int startSeat = Integer.parseInt(filter.getStart());
                        int endSeat = Integer.parseInt(filter.getEnd());
                        return bookingRepository.findByTotalSeatBetween(startSeat, endSeat, pageable);
                    case "totalPrice":
                        double startPrice = Double.parseDouble(filter.getStart());
                        double endPrice = Double.parseDouble(filter.getEnd());
                        return bookingRepository.findByTotalPriceMovieBetween(startPrice, endPrice, pageable);
                    default:
                        break;
                }
            } catch (NumberFormatException e) {
                throw new HttpBadRequest("Start and end values must be valid numbers for filtering.");
            }
        }
        return bookingRepository.findAllActive(pageable);
    }

    @Override
    public List<BookingSeat> getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            throw new HttpNotFound("Booking not found");
        }
        return booking.getBookingSeats();
    }

    @Override
    @Transactional
    public void changeBookingStatus(Long bookingId, PaymentStatus newStatus) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new HttpNotFound("Booking not found"));

        Payment payment = paymentRepository.findByBooking(booking);
        if (payment == null) {
            throw new HttpNotFound("Payment not found");
        }

        PaymentStatus currentStatus = payment.getPaymentStatus();
        if (currentStatus == PaymentStatus.COMPLETED) {
            throw new HttpBadRequest("Cannot change status once payment is already COMPLETED.");
        }

        payment.setPaymentStatus(newStatus);

        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBooking(booking);

        if (newStatus == PaymentStatus.COMPLETED) {
            payment.setPaymentTime(LocalDateTime.now());
            for (BookingSeat bs : bookingSeats) {
                bs.setStatusSeat(StatusSeat.BOOKED);
                bookingSeatRepository.save(bs);
            }
            User user = booking.getUser();
            user.setPoints(user.getPoints() + booking.getTotalSeat());
            userRepository.save(user);
            if (booking.getRewardCode() != null) {
                RewardCode rewardCode = booking.getRewardCode();
                rewardCode.setUsed(true);
                rewardCodeRepository.save(rewardCode);
            }
        } else if (newStatus == PaymentStatus.FAILED || newStatus == PaymentStatus.CANCELLED) {
            for (BookingSeat bs : bookingSeats) {
                bs.setStatusSeat(StatusSeat.AVAILABLE);
                bookingSeatRepository.save(bs);
            }
        }
        paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public Booking createBooking(BookingDto bookingDto) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User user = null;
        if (principal instanceof MyUserDetails) {
            user = ((MyUserDetails) principal).getUser();
        } else if (principal instanceof String) {
            user = userRepository.findByEmail((String) principal);
        }
        if (user == null) {
            throw new HttpBadRequest("You must be logged in to create a booking");
        }

        ShowTime showTime = showTimeRepository.findById(bookingDto.getShowTimeId())
                .orElseThrow(() -> new HttpNotFound("ShowTime not found"));

        if (Boolean.TRUE.equals(showTime.getIsDeleted())) {
            throw new HttpBadRequest("ShowTime does not exist");
        }

        List<Seat> seats = seatRepository.findAllById(bookingDto.getSeatIds());
        if (seats.size() != bookingDto.getSeatIds().size()) {
            throw new HttpBadRequest("Some seats are invalid");
        }
        Long screenId = showTime.getScreen().getId();
        for (Seat seat : seats) {
            if (!seat.getScreen().getId().equals(screenId)) {
                throw new HttpBadRequest("Seat " + seat.getSeatNumber() + " does not belong to ShowTime's screen");
            }
            Optional<BookingSeat> bs = bookingSeatRepository.findByShowTimeAndSeat(showTime, seat);
            if (bs.isPresent() && (bs.get().getStatusSeat() == StatusSeat.RESERVED || bs.get().getStatusSeat() == StatusSeat.BOOKED)) {
                throw new HttpBadRequest("Ghế " + seat.getSeatNumber() + " đã được đặt hoặc giữ chỗ ở suất này.");
            }
        }

        MovieType movieType = showTime.getMovie().getMovieType();
        LocalDateTime showStart = showTime.getStartTime();
        DayOfWeek dayOfWeek = showStart.getDayOfWeek();
        boolean isWeekend = (dayOfWeek == DayOfWeek.FRIDAY
                || dayOfWeek == DayOfWeek.SATURDAY
                || dayOfWeek == DayOfWeek.SUNDAY);

        double totalPrice = 0.0;
        for (Seat seat : seats) {
            TicketPrice tp = ticketPriceRepository.findValidTicketPriceByDayType(
                    seat.getSeatType(), movieType, isWeekend, showStart.toLocalTime()
            );
            if (tp == null) {
                throw new HttpNotFound("No ticket price found for seat type: " + seat.getSeatType()
                        + " on " + (isWeekend ? "weekend" : "weekday"));
            }
            totalPrice += tp.getPrice();
        }

        Discount discount = null;
        if (bookingDto.getDiscountCode() != null && !bookingDto.getDiscountCode().isEmpty()) {
            discount = discountRepository.findByCodeAndIsDeletedFalse(bookingDto.getDiscountCode());
            if (discount != null
                    && !showStart.isBefore(discount.getStartTime())
                    && !showStart.isAfter(discount.getEndTime())) {
                totalPrice = totalPrice * (1 - discount.getPercentage() / 100.0);
            } else {
                discount = null;
            }
        }

        RewardCode rewardCode = null;
        if (bookingDto.getRewardCode() != null && !bookingDto.getRewardCode().isEmpty()) {
            rewardCode = rewardCodeRepository.findByCodeAndIsDeletedFalse(bookingDto.getRewardCode());
            if (rewardCode != null) {
                if (rewardCode.getUser().getId().equals(user.getId())
                        && !rewardCode.getUsed()
                        && rewardCode.getExpirationDate().isAfter(LocalDateTime.now())) {
                    totalPrice = totalPrice * (1 - rewardCode.getPercentage() / 100.0);
                } else {
                    rewardCode = null;
                }
            }
        }

        Booking booking = Booking.builder()
                .totalSeat(seats.size())
                .totalPriceMovie(totalPrice)
                .showTime(showTime)
                .user(user)
                .discount(discount)
                .rewardCode(rewardCode)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        booking = bookingRepository.save(booking);

        for (Seat seat : seats) {
            BookingSeat bs = BookingSeat.builder()
                    .seat(seat)
                    .booking(booking)
                    .showTime(showTime)
                    .quantity(1)
                    .statusSeat(StatusSeat.RESERVED)
                    .createdAt(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            bookingSeatRepository.save(bs);
        }

        PaymentProvider paymentProvider = paymentProviderRepository.findById(bookingDto.getPaymentProviderId())
                .orElseThrow(() -> new HttpNotFound("Payment provider not found"));

        Payment payment = Payment.builder()
                .paymentProvider(paymentProvider)
                .paymentStatus(PaymentStatus.PENDING)
                .paymentTime(null)
                .amount(totalPrice)
                .transactionId(UUID.randomUUID().toString())
                .booking(booking)
                .isDeleted(false)
                .build();
        paymentRepository.save(payment);

        sendPaymentConfirmationEmail(user, booking, payment);

        return booking;
    }

    @Override
    @Transactional
    public void confirmPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new HttpNotFound("Booking not found"));
        Payment payment = paymentRepository.findByBooking(booking);
        if (payment == null) {
            throw new HttpNotFound("Payment not found");
        }
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new HttpBadRequest("Payment not in PENDING state");
        }

        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.setPaymentTime(LocalDateTime.now());
        paymentRepository.save(payment);

        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBooking(booking);
        for (BookingSeat bs : bookingSeats) {
            bs.setStatusSeat(StatusSeat.BOOKED);
            bookingSeatRepository.save(bs);
        }

        User user = booking.getUser();
        user.setPoints(user.getPoints() + booking.getTotalSeat());
        userRepository.save(user);

        if (booking.getRewardCode() != null) {
            RewardCode rewardCode = booking.getRewardCode();
            rewardCode.setUsed(true);
            rewardCodeRepository.save(rewardCode);
        }

        try {
            String qrContent = String.format(
                    "Booking ID: %d\nMovie: %s\nShowtime: %s\nSeats: %s\nTotal Price: %.0f VND\nTransaction ID: %s",
                    booking.getId(),
                    booking.getShowTime().getMovie().getTitle(),
                    booking.getShowTime().getStartTime().toString(),
                    bookingSeats.stream().map(bs -> bs.getSeat().getSeatNumber()).reduce((a, b) -> a + ", " + b).orElse(""),
                    payment.getAmount(),
                    payment.getTransactionId());

            BufferedImage qrImage = generateQRCodeImage(qrContent, 250);
            sendEmailWithQRCode(user, booking, payment, qrImage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendEmailWithQRCode(User user, Booking booking, Payment payment, BufferedImage qrImage) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(user.getEmail());
        helper.setSubject("Booking Confirmation - Movie Ticket Payment with QR Code");

        String body = String.format("Hello %s %s,\n\nYour booking has been confirmed!\nTransaction ID: %s\nTotal amount: %.0f VND\nMovie: %s\nShowtime: %s\nSeats: %d\n\nPlease find your booking QR code attached.\n\nThank you!",
                user.getFirstName(), user.getLastName(),
                payment.getTransactionId(),
                payment.getAmount(),
                booking.getShowTime().getMovie().getTitle(),
                booking.getShowTime().getStartTime().toString(),
                booking.getTotalSeat());

        helper.setText(body);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(qrImage, "png", baos);
        ByteArrayResource resource = new ByteArrayResource(baos.toByteArray());

        helper.addAttachment("booking-qrcode.png", resource);

        mailSender.send(message);
    }

    private void sendPaymentConfirmationEmail(User user, Booking booking, Payment payment) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setSubject("Booking Confirmation - Movie Ticket Payment");

            List<Seat> seatPosition = seatRepository.findAllById(
                    bookingSeatRepository.findByBooking(booking).stream()
                            .map(bs -> bs.getSeat().getId())
                            .toList()
            );

            String body = String.format(
                    "Hello %s %s,\n\n"
                            + "Your booking has been successfully placed!\n\n"
                            + "Transaction ID: %s\n"
                            + "Total amount: %.0f VND\n"
                            + "Title movie: %s\n"
                            + "Booking time: %s\n"
                            + "Showtime: %s - %s\n"
                            + "Number of seats: %d\n\n"
                            + "position seat: %s\n\n"
                            + "If you have any questions, please contact our support team.\n\n"
                            + "Thank you for choosing our service!",
                    user.getFirstName(), user.getLastName(),
                    payment.getTransactionId(),
                    payment.getAmount(),
                    booking.getShowTime().getMovie().getTitle(),
                    booking.getCreatedAt(),
                    booking.getShowTime().getStartTime(), booking.getShowTime().getEndTime(),
                    booking.getTotalSeat(),
                    seatPosition.stream().map(Seat::getSeatNumber).reduce((a, b) -> a + ", " + b).orElse("")
            );

            helper.setText(body, false);
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private BufferedImage generateQRCodeImage(String text, int size) {
        QrCode qr = QrCode.encodeText(text, QrCode.Ecc.MEDIUM);

        final int scale = size / qr.size;
        final int border = 4;
        int imgSize = (qr.size + border * 2) * scale;
        BufferedImage img = new BufferedImage(imgSize, imgSize, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < imgSize; y++) {
            for (int x = 0; x < imgSize; x++) {
                int qrX = (x / scale) - border;
                int qrY = (y / scale) - border;
                boolean dark = qrX >= 0 && qrX < qr.size && qrY >= 0 && qrY < qr.size && qr.getModule(qrX, qrY);
                img.setRGB(x, y, dark ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
            }
        }
        return img;
    }
}
