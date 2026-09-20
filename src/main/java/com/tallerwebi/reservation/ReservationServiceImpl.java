package com.tallerwebi.reservation;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.UserRepository;
import com.tallerwebi.user.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("reservationService")
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    @Autowired
    public ReservationServiceImpl(ReservationRepository reservationRepository, UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Reservation createReservation(Reservation reservation, String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new RuntimeException("Access Denied: Only customers can create reservations.");
        }
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getCustomerReservations(String customerEmail) {
        User user = userRepository.findByEmail(customerEmail);
        if (!(user instanceof Customer customer)) {
            throw new RuntimeException("Access Denied: Only customers can view reservations.");
        }
        return reservationRepository.findByCustomer(customer);
    }

    @Override
    public Reservation findById(UUID id) {
        return reservationRepository.findById(id);
    }
}
