package com.example.driver_service.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "drivers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Driver {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", updatable = false, nullable = false)
	private UUID id;
	
	@Column(name = "email", nullable = false, unique = true)
	private String email;
	
	@Column(name = "password_hash", nullable = false)
	private String passwordHash;
	
	@Column(name = "first_name", nullable = false)
	private String firstName;
	
	@Column(name = "last_name", nullable = false)
	private String lastName;
	
	@Column(name = "phone", nullable = false, unique = true, length = 20)
	private String phone;
	
	@Column(name = "license_number", nullable = false, unique = true)
	private String licenseNumber;
	
	@Column(name = "rating", nullable = false, precision = 3, scale = 2)
	@Builder.Default
	private BigDecimal rating = BigDecimal.valueOf(5.00);
	
	@Column(name = "is_online", nullable = false)
	@Builder.Default
	private Boolean isOnline = false;
	
	@Column(name = "current_lat", precision = 9, scale = 6)
	private BigDecimal currentLat;
	
	@Column(name = "current_lng", precision = 9, scale = 6)
	private BigDecimal currentLng;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "verification_status", nullable = false)
	@Builder.Default
	private VerificationStatus verificationStatus = VerificationStatus.PENDING;
	
	@CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
    
    @OneToOne(mappedBy = "driver", cascade = CascadeType.ALL, orphanRemoval = true)
    private Vehicle vehicle;
    
    @OneToMany(mappedBy = "driver", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DriverDocument> driverDocuments = new ArrayList<>();
}
