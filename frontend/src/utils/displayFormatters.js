const enumLabels = {
    GENERAL_KNOWLEDGE: "GENERAL KNOWLEDGE",
    GENEREAL_KNWOLEDGE: "GENERAL KNOWLEDGE",
    WAITING_FOR_PAYMENT: "WAITING FOR PAYMENT",
    WAITIG_FOR_PAYMENT: "WAITING FOR PAYMENT",
};

export function formatEnumLabel(value, fallback = "UNKNOWN") {
    if (!value) {
        return fallback;
    }

    return enumLabels[value] || value.replaceAll("_", " ");
}

export function getRegistrationStatusClass(status) {
    if (status === "PAID") {
        return "registration-paid";
    }

    if (status === "EXPIRED" || status === "CANCELLED") {
        return "registration-cancelled";
    }

    if (status === "WAITING_FOR_PAYMENT" || status === "WAITIG_FOR_PAYMENT") {
        return "registration-waiting";
    }

    return "";
}
