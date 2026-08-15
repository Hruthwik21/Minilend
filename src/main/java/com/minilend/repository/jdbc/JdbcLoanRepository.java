package com.minilend.repository.jdbc;

import com.minilend.model.*;
import com.minilend.repository.LoanRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL-backed implementation of LoanRepository, used in production in
 * place of the in-memory implementation. Demonstrates the JDBC access
 * pattern (PreparedStatement, try-with-resources, ResultSet mapping)
 * against the schema defined in schema.sql.
 *
 * Note: application/offer lookups here return partially-hydrated domain
 * objects (borrower/lender are stubbed by id) - a production version would
 * join against borrowers/lenders or delegate to their repositories to fully
 * rehydrate the object graph.
 */
public class JdbcLoanRepository implements LoanRepository {

    @Override
    public LoanApplication saveApplication(LoanApplication application) {
        String sql = """
                INSERT INTO loan_applications (id, borrower_id, requested_amount, tenure_months, purpose, status, applied_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status
                """;
        try (Connection conn = JdbcConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, java.util.UUID.fromString(application.getId()));
            ps.setObject(2, java.util.UUID.fromString(application.getBorrower().getId()));
            ps.setBigDecimal(3, application.getRequestedAmount());
            ps.setInt(4, application.getTenureMonths());
            ps.setString(5, application.getPurpose());
            ps.setString(6, application.getStatus().name());
            ps.setTimestamp(7, Timestamp.valueOf(application.getAppliedAt()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save loan application", e);
        }
        return application;
    }

    @Override
    public Optional<LoanApplication> findApplicationById(String id) {
        // Left as an extension point: would join borrowers table and
        // rehydrate a full LoanApplication + Borrower graph.
        throw new UnsupportedOperationException(
                "Full rehydration requires joining borrowers - wire up BorrowerRepository here");
    }

    @Override
    public List<LoanApplication> findApplicationsByBorrowerId(String borrowerId) {
        throw new UnsupportedOperationException(
                "Full rehydration requires joining borrowers - wire up BorrowerRepository here");
    }

    @Override
    public LoanOffer saveOffer(LoanOffer offer) {
        String sql = """
                INSERT INTO loan_offers
                    (id, application_id, lender_id, approved_amount, interest_rate,
                     interest_type, tenure_months, emi_amount, status, valid_till)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status
                """;
        try (Connection conn = JdbcConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, java.util.UUID.fromString(offer.getId()));
            ps.setObject(2, java.util.UUID.fromString(offer.getApplication().getId()));
            ps.setObject(3, java.util.UUID.fromString(offer.getLender().getId()));
            ps.setBigDecimal(4, offer.getApprovedAmount());
            ps.setBigDecimal(5, offer.getInterestRate());
            ps.setString(6, offer.getInterestType().name());
            ps.setInt(7, offer.getTenureMonths());
            ps.setBigDecimal(8, offer.getEmiAmount());
            ps.setString(9, offer.getStatus().name());
            ps.setTimestamp(10, Timestamp.valueOf(offer.getValidTill()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save loan offer", e);
        }
        return offer;
    }

    @Override
    public Optional<LoanOffer> findOfferById(String id) {
        throw new UnsupportedOperationException(
                "Full rehydration requires joining lenders/applications - wire up their repositories here");
    }

    @Override
    public List<LoanOffer> findOffersByApplicationId(String applicationId) {
        throw new UnsupportedOperationException(
                "Full rehydration requires joining lenders/applications - wire up their repositories here");
    }
}
