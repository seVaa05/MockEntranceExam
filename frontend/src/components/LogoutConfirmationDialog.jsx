import {useEffect, useRef} from "react";

function LogoutConfirmationDialog({isOpen, onCancel, onConfirm}) {
    const cancelButtonRef = useRef(null);

    useEffect(() => {
        if (!isOpen) {
            return undefined;
        }

        cancelButtonRef.current?.focus();

        function handleKeyDown(event) {
            if (event.key === "Escape") {
                onCancel();
            }
        }

        document.addEventListener("keydown", handleKeyDown);

        return () => {
            document.removeEventListener("keydown", handleKeyDown);
        };
    }, [isOpen, onCancel]);

    if (!isOpen) {
        return null;
    }

    return (
        <div className="modal-backdrop app-modal-backdrop" role="presentation" onMouseDown={onCancel}>
            <section
                className="confirm-modal logout-confirm-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="logout-confirm-title"
                onMouseDown={(event) => event.stopPropagation()}
            >
                <h3 id="logout-confirm-title">Are you sure you want to log out?</h3>
                <p>You will need to log in again to continue using the portal.</p>

                <div className="modal-actions">
                    <button type="button" className="danger-button" onClick={onConfirm}>
                        Logout
                    </button>
                    <button
                        type="button"
                        className="ghost-button"
                        onClick={onCancel}
                        ref={cancelButtonRef}
                    >
                        Cancel
                    </button>
                </div>
            </section>
        </div>
    );
}

export default LogoutConfirmationDialog;
