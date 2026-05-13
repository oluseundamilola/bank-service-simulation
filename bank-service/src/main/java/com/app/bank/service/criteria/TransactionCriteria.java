package com.app.bank.service.criteria;

import com.app.bank.domain.enumeration.TransactionStatus;
import com.app.bank.domain.enumeration.TransactionType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.app.bank.domain.Transaction} entity. This class is used
 * in {@link com.app.bank.web.rest.TransactionResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /transactions?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransactionCriteria implements Serializable, Criteria {

    /**
     * Class for filtering TransactionType
     */
    public static class TransactionTypeFilter extends Filter<TransactionType> {

        public TransactionTypeFilter() {}

        public TransactionTypeFilter(TransactionTypeFilter filter) {
            super(filter);
        }

        @Override
        public TransactionTypeFilter copy() {
            return new TransactionTypeFilter(this);
        }
    }

    /**
     * Class for filtering TransactionStatus
     */
    public static class TransactionStatusFilter extends Filter<TransactionStatus> {

        public TransactionStatusFilter() {}

        public TransactionStatusFilter(TransactionStatusFilter filter) {
            super(filter);
        }

        @Override
        public TransactionStatusFilter copy() {
            return new TransactionStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter transactionReference;

    private BigDecimalFilter amount;

    private TransactionTypeFilter transactionType;

    private TransactionStatusFilter status;

    private StringFilter deviceId;

    private StringFilter ipAddress;

    private StringFilter location;

    private StringFilter narration;

    private InstantFilter createdAt;

    private InstantFilter completedAt;

    private BooleanFilter isBlocked;

    private LongFilter fromAccountId;

    private LongFilter toAccountId;

    private Boolean distinct;

    public TransactionCriteria() {}

    public TransactionCriteria(TransactionCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.transactionReference = other.optionalTransactionReference().map(StringFilter::copy).orElse(null);
        this.amount = other.optionalAmount().map(BigDecimalFilter::copy).orElse(null);
        this.transactionType = other.optionalTransactionType().map(TransactionTypeFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(TransactionStatusFilter::copy).orElse(null);
        this.deviceId = other.optionalDeviceId().map(StringFilter::copy).orElse(null);
        this.ipAddress = other.optionalIpAddress().map(StringFilter::copy).orElse(null);
        this.location = other.optionalLocation().map(StringFilter::copy).orElse(null);
        this.narration = other.optionalNarration().map(StringFilter::copy).orElse(null);
        this.createdAt = other.optionalCreatedAt().map(InstantFilter::copy).orElse(null);
        this.completedAt = other.optionalCompletedAt().map(InstantFilter::copy).orElse(null);
        this.isBlocked = other.optionalIsBlocked().map(BooleanFilter::copy).orElse(null);
        this.fromAccountId = other.optionalFromAccountId().map(LongFilter::copy).orElse(null);
        this.toAccountId = other.optionalToAccountId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public TransactionCriteria copy() {
        return new TransactionCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getTransactionReference() {
        return transactionReference;
    }

    public Optional<StringFilter> optionalTransactionReference() {
        return Optional.ofNullable(transactionReference);
    }

    public StringFilter transactionReference() {
        if (transactionReference == null) {
            setTransactionReference(new StringFilter());
        }
        return transactionReference;
    }

    public void setTransactionReference(StringFilter transactionReference) {
        this.transactionReference = transactionReference;
    }

    public BigDecimalFilter getAmount() {
        return amount;
    }

    public Optional<BigDecimalFilter> optionalAmount() {
        return Optional.ofNullable(amount);
    }

    public BigDecimalFilter amount() {
        if (amount == null) {
            setAmount(new BigDecimalFilter());
        }
        return amount;
    }

    public void setAmount(BigDecimalFilter amount) {
        this.amount = amount;
    }

    public TransactionTypeFilter getTransactionType() {
        return transactionType;
    }

    public Optional<TransactionTypeFilter> optionalTransactionType() {
        return Optional.ofNullable(transactionType);
    }

    public TransactionTypeFilter transactionType() {
        if (transactionType == null) {
            setTransactionType(new TransactionTypeFilter());
        }
        return transactionType;
    }

    public void setTransactionType(TransactionTypeFilter transactionType) {
        this.transactionType = transactionType;
    }

    public TransactionStatusFilter getStatus() {
        return status;
    }

    public Optional<TransactionStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public TransactionStatusFilter status() {
        if (status == null) {
            setStatus(new TransactionStatusFilter());
        }
        return status;
    }

    public void setStatus(TransactionStatusFilter status) {
        this.status = status;
    }

    public StringFilter getDeviceId() {
        return deviceId;
    }

    public Optional<StringFilter> optionalDeviceId() {
        return Optional.ofNullable(deviceId);
    }

    public StringFilter deviceId() {
        if (deviceId == null) {
            setDeviceId(new StringFilter());
        }
        return deviceId;
    }

    public void setDeviceId(StringFilter deviceId) {
        this.deviceId = deviceId;
    }

    public StringFilter getIpAddress() {
        return ipAddress;
    }

    public Optional<StringFilter> optionalIpAddress() {
        return Optional.ofNullable(ipAddress);
    }

    public StringFilter ipAddress() {
        if (ipAddress == null) {
            setIpAddress(new StringFilter());
        }
        return ipAddress;
    }

    public void setIpAddress(StringFilter ipAddress) {
        this.ipAddress = ipAddress;
    }

    public StringFilter getLocation() {
        return location;
    }

    public Optional<StringFilter> optionalLocation() {
        return Optional.ofNullable(location);
    }

    public StringFilter location() {
        if (location == null) {
            setLocation(new StringFilter());
        }
        return location;
    }

    public void setLocation(StringFilter location) {
        this.location = location;
    }

    public StringFilter getNarration() {
        return narration;
    }

    public Optional<StringFilter> optionalNarration() {
        return Optional.ofNullable(narration);
    }

    public StringFilter narration() {
        if (narration == null) {
            setNarration(new StringFilter());
        }
        return narration;
    }

    public void setNarration(StringFilter narration) {
        this.narration = narration;
    }

    public InstantFilter getCreatedAt() {
        return createdAt;
    }

    public Optional<InstantFilter> optionalCreatedAt() {
        return Optional.ofNullable(createdAt);
    }

    public InstantFilter createdAt() {
        if (createdAt == null) {
            setCreatedAt(new InstantFilter());
        }
        return createdAt;
    }

    public void setCreatedAt(InstantFilter createdAt) {
        this.createdAt = createdAt;
    }

    public InstantFilter getCompletedAt() {
        return completedAt;
    }

    public Optional<InstantFilter> optionalCompletedAt() {
        return Optional.ofNullable(completedAt);
    }

    public InstantFilter completedAt() {
        if (completedAt == null) {
            setCompletedAt(new InstantFilter());
        }
        return completedAt;
    }

    public void setCompletedAt(InstantFilter completedAt) {
        this.completedAt = completedAt;
    }

    public BooleanFilter getIsBlocked() {
        return isBlocked;
    }

    public Optional<BooleanFilter> optionalIsBlocked() {
        return Optional.ofNullable(isBlocked);
    }

    public BooleanFilter isBlocked() {
        if (isBlocked == null) {
            setIsBlocked(new BooleanFilter());
        }
        return isBlocked;
    }

    public void setIsBlocked(BooleanFilter isBlocked) {
        this.isBlocked = isBlocked;
    }

    public LongFilter getFromAccountId() {
        return fromAccountId;
    }

    public Optional<LongFilter> optionalFromAccountId() {
        return Optional.ofNullable(fromAccountId);
    }

    public LongFilter fromAccountId() {
        if (fromAccountId == null) {
            setFromAccountId(new LongFilter());
        }
        return fromAccountId;
    }

    public void setFromAccountId(LongFilter fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public LongFilter getToAccountId() {
        return toAccountId;
    }

    public Optional<LongFilter> optionalToAccountId() {
        return Optional.ofNullable(toAccountId);
    }

    public LongFilter toAccountId() {
        if (toAccountId == null) {
            setToAccountId(new LongFilter());
        }
        return toAccountId;
    }

    public void setToAccountId(LongFilter toAccountId) {
        this.toAccountId = toAccountId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final TransactionCriteria that = (TransactionCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(transactionReference, that.transactionReference) &&
            Objects.equals(amount, that.amount) &&
            Objects.equals(transactionType, that.transactionType) &&
            Objects.equals(status, that.status) &&
            Objects.equals(deviceId, that.deviceId) &&
            Objects.equals(ipAddress, that.ipAddress) &&
            Objects.equals(location, that.location) &&
            Objects.equals(narration, that.narration) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(completedAt, that.completedAt) &&
            Objects.equals(isBlocked, that.isBlocked) &&
            Objects.equals(fromAccountId, that.fromAccountId) &&
            Objects.equals(toAccountId, that.toAccountId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            transactionReference,
            amount,
            transactionType,
            status,
            deviceId,
            ipAddress,
            location,
            narration,
            createdAt,
            completedAt,
            isBlocked,
            fromAccountId,
            toAccountId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransactionCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalTransactionReference().map(f -> "transactionReference=" + f + ", ").orElse("") +
            optionalAmount().map(f -> "amount=" + f + ", ").orElse("") +
            optionalTransactionType().map(f -> "transactionType=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalDeviceId().map(f -> "deviceId=" + f + ", ").orElse("") +
            optionalIpAddress().map(f -> "ipAddress=" + f + ", ").orElse("") +
            optionalLocation().map(f -> "location=" + f + ", ").orElse("") +
            optionalNarration().map(f -> "narration=" + f + ", ").orElse("") +
            optionalCreatedAt().map(f -> "createdAt=" + f + ", ").orElse("") +
            optionalCompletedAt().map(f -> "completedAt=" + f + ", ").orElse("") +
            optionalIsBlocked().map(f -> "isBlocked=" + f + ", ").orElse("") +
            optionalFromAccountId().map(f -> "fromAccountId=" + f + ", ").orElse("") +
            optionalToAccountId().map(f -> "toAccountId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
