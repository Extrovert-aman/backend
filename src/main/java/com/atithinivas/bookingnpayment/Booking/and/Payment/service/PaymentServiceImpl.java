
package com.atithinivas.bookingnpayment.Booking.and.Payment.service;

import com.atithinivas.bookingnpayment.Booking.and.Payment.client.LoyaltyClient;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.BookingRequestDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.BookingResponseDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.LoyaltyRequestDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.LoyaltyResponseDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.PaymentBookingResponseDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.PaymentRequestDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.dto.PaymentResponseDTO;
import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Booking;
import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Booking.Status;
import com.atithinivas.bookingnpayment.Booking.and.Payment.model.Payment;
import com.atithinivas.bookingnpayment.Booking.and.Payment.repository.BookingRepository;
import com.atithinivas.bookingnpayment.Booking.and.Payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private LoyaltyClient loyaltyClient;

    @Override
    public List<PaymentResponseDTO> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(PaymentResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<PaymentResponseDTO> getPaymentById(Integer paymentId) {
        return paymentRepository.findById(paymentId)
                .map(PaymentResponseDTO::fromEntity);
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByUserId(Integer userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(PaymentResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponseDTO> getPaymentsByBookingId(Integer bookingId) {
        return paymentRepository.findByBookingId(bookingId).stream() // Updated method name
                .map(PaymentResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

@Override
@Transactional
public PaymentBookingResponseDTO createPayment(PaymentRequestDTO request, int userId) throws Exception {
    // Step 1: Validate credit card details
    if ("CREDIT_CARD".equalsIgnoreCase(request.getPaymentMethod())) {
        if (request.getCardNumber() == null || !isLuhnValid(request.getCardNumber())) {
            throw new IllegalArgumentException("Invalid credit card number.");
        }
        if (request.getExpiryDate() == null || request.getCvv() == null) {
            throw new IllegalArgumentException("Expiry date and CVV are required for credit card payments.");
        }
    }

    // Step 2: Save payment without bookingId
    Payment newPayment = new Payment();
    newPayment.setUserId(userId);
    newPayment.setAmount(request.getAmount());
    newPayment.setBookingId(request.getBookingId());
    newPayment.setPaymentMethod(request.getPaymentMethod());
    newPayment.setStatus(Payment.Status.COMPLETED);

    Payment savedPayment = paymentRepository.save(newPayment);

    // Step 3: Create booking
    BookingRequestDTO booking = new BookingRequestDTO();
    booking.setPaymentId(savedPayment.getPaymentId());
    booking.setCheckInDate(request.getCheckInDate());
    booking.setCheckOutDate(request.getCheckOutDate());
    booking.setHotelId(request.getHotelId());
    booking.setRoomId(request.getRoomId());

    BookingResponseDTO bookingDTO = bookingService.createBooking(booking, userId);

    // Step 4: Update payment with bookingId
    savedPayment.setBookingId(bookingDTO.getBookingId());
    paymentRepository.save(savedPayment);

    // Step 5: Redeem loyalty points
    if (request.getLoyaltyPoints() != null && request.getLoyaltyPoints() > 0) {
        LoyaltyRequestDTO loyaltyRequestDTO = new LoyaltyRequestDTO();
        loyaltyRequestDTO.setBookingId(bookingDTO.getBookingId());
        loyaltyRequestDTO.setPoints(request.getLoyaltyPoints());
        loyaltyRequestDTO.setUserId(userId);

        LoyaltyResponseDTO loyaltyResponseDTO = loyaltyClient.redeem(loyaltyRequestDTO, "USER", userId);
        if (!loyaltyResponseDTO.getIsSuccess()) {
            throw new RuntimeException("Failed to redeem points: " + loyaltyResponseDTO.getMessage());
        }
    }

    // Step 6: Return combined response
    PaymentResponseDTO paymentDTO = PaymentResponseDTO.fromEntity(savedPayment);
    return PaymentBookingResponseDTO.fromDTOs(paymentDTO, bookingDTO);
}


    @Override
    @Transactional
    public PaymentResponseDTO updatePaymentStatus(Integer paymentId, Payment.Status status) throws Exception {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new Exception("Payment not found with ID: " + paymentId));

        if (status != null) {
            payment.setStatus(status);
        }

        Payment updatedPayment = paymentRepository.save(payment);
        return PaymentResponseDTO.fromEntity(updatedPayment);
    }

    @Override
    @Transactional
    public void deletePayment(Integer paymentId) {
        if (!paymentRepository.existsById(paymentId)) {
            throw new RuntimeException("Payment not found with ID: " + paymentId);
        }
        paymentRepository.deleteById(paymentId);
    }

    /**
     * Validates a credit card number using the Luhn algorithm.
     * @param cardNumber The card number to validate.
     * @return true if the card number is valid, false otherwise.
     */
    private boolean isLuhnValid(String cardNumber) {
        if (cardNumber == null) {
            return false;
        }
        String sanitizedCardNumber = cardNumber.replaceAll("\\s+", "");
        if (!sanitizedCardNumber.matches("\\d+")) {
            return false; // Not a number
        }

        int nDigits = sanitizedCardNumber.length();
        int nSum = 0;
        boolean isSecond = false;
        for (int i = nDigits - 1; i >= 0; i--) {
            int d = sanitizedCardNumber.charAt(i) - '0';
            if (isSecond) {
                d = d * 2;
            }
            nSum += d / 10;
            nSum += d % 10;
            isSecond = !isSecond;
        }
        return (nSum % 10 == 0);
    }
}