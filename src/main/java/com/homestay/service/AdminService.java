package com.homestay.service;

import com.homestay.dto.DashboardDto;
import com.homestay.entity.*;
import com.homestay.exception.ResourceNotFoundException;
import com.homestay.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final HomestayRepository homestayRepository;
    private final BookingRepository bookingRepository;
    private final ReportRepository reportRepository;

    public AdminService(UserRepository userRepository, HomestayRepository homestayRepository,
                        BookingRepository bookingRepository, ReportRepository reportRepository) {
        this.userRepository = userRepository;
        this.homestayRepository = homestayRepository;
        this.bookingRepository = bookingRepository;
        this.reportRepository = reportRepository;
    }

    public DashboardDto getDashboard() {
        return new DashboardDto(
                userRepository.count(),
                userRepository.countByRole(User.Role.TOURIST),
                userRepository.countByRole(User.Role.HOST),
                userRepository.countByRole(User.Role.GUIDE),
                bookingRepository.count(),
                homestayRepository.count(),
                homestayRepository.countByStatus(Homestay.Status.PENDING),
                reportRepository.findByStatus(Report.Status.OPEN).size()
        );
    }

    public List<User> getAllUsers() { return userRepository.findAll(); }

    public void deleteUser(Long id) { userRepository.deleteById(id); }

    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }

    public List<Report> getAllReports() { return reportRepository.findAll(); }

    public Report updateReportStatus(Long id, Report.Status status) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));
        report.setStatus(status);
        return reportRepository.save(report);
    }
}
