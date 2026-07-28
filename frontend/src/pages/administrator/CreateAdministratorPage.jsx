import {useState} from "react";
import {createAdministrator} from "../../services/administratorService";

const emptyForm = {
    firstName: "",
    lastName: "",
    email: "",
    password: "",
};

function CreateAdministratorPage() {
    const [formData, setFormData] = useState(emptyForm);
    const [fieldErrors, setFieldErrors] = useState({});
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [isSubmitting, setIsSubmitting] = useState(false);

    function updateField(field, value) {
        setFormData((currentFormData) => ({...currentFormData, [field]: value}));
        setFieldErrors((currentErrors) => ({...currentErrors, [field]: ""}));
    }

    function validateForm() {
        const nextErrors = {};

        Object.entries(formData).forEach(([field, value]) => {
            if (!String(value).trim()) {
                nextErrors[field] = "This field is required.";
            }
        });

        if (formData.email.trim() && !formData.email.includes("@")) {
            nextErrors.email = "Please enter a valid email address.";
        }

        setFieldErrors(nextErrors);
        return Object.keys(nextErrors).length === 0;
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setError("");
        setMessage("");

        if (!validateForm()) {
            return;
        }

        setIsSubmitting(true);

        try {
            await createAdministrator({
                firstName: formData.firstName.trim(),
                lastName: formData.lastName.trim(),
                email: formData.email.trim(),
                password: formData.password,
            });

            setFormData(emptyForm);
            setMessage("Administrator was registered successfully.");
        } catch (requestError) {
            setError(requestError.response?.data?.message || "Administrator could not be registered.");
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <section className="content-panel">
            <h2>Register Administrator</h2>
            <p>Create a new administrator account for the system.</p>

            <form className="registration-form" onSubmit={handleSubmit} noValidate>
                <div className="form-row">
                    <label>
                        First name
                        <input
                            value={formData.firstName}
                            onChange={(event) => updateField("firstName", event.target.value)}
                            placeholder="Enter first name"
                        />
                        {fieldErrors.firstName && <span className="field-error">{fieldErrors.firstName}</span>}
                    </label>

                    <label>
                        Last name
                        <input
                            value={formData.lastName}
                            onChange={(event) => updateField("lastName", event.target.value)}
                            placeholder="Enter last name"
                        />
                        {fieldErrors.lastName && <span className="field-error">{fieldErrors.lastName}</span>}
                    </label>
                </div>

                <label>
                    Email address
                    <input
                        type="email"
                        value={formData.email}
                        onChange={(event) => updateField("email", event.target.value)}
                        placeholder="email@email.com"
                    />
                    {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
                </label>

                <label>
                    Password
                    <input
                        type="password"
                        value={formData.password}
                        onChange={(event) => updateField("password", event.target.value)}
                        placeholder="Enter password"
                    />
                    {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
                </label>

                {message && <p className="panel-success">{message}</p>}
                {error && <p className="panel-error">{error}</p>}

                <div className="form-actions">
                    <button type="submit" disabled={isSubmitting}>
                        {isSubmitting ? "Registering..." : "Register Administrator"}
                    </button>
                </div>
            </form>
        </section>
    );
}

export default CreateAdministratorPage;
