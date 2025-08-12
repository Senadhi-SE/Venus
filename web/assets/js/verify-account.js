
async function verifyCode(inputs, errorMsg, button) {
    const enabledInputs = Array.from(inputs).filter(input => !input.disabled);

    const allFilled = enabledInputs.every(input => input.value.trim() !== "" && input.value.length === 1);

    if (!allFilled) {
        errorMsg.textContent = "Please enter all digits of the verification code.";
        const firstEmpty = enabledInputs.find(input => input.value.trim() === "");
        if (firstEmpty)
            firstEmpty.focus();
        return;
    }

    const code = enabledInputs.map(input => input.value).join("");
    errorMsg.textContent = "";
    console.log("Verification code entered:", code);

    // Optionally disable button after verification to prevent multiple submits
    button.disabled = true;
    button.classList.remove("active");

    const vcode = {
        "verification-code":code
    };
    
    const response = await fetch("UserVerificationController",{
        method:"POST",
        headers:{
            "Content-Type":"application/json"
        },
        body:JSON.stringify(vcode)
    });
    
    if(response.ok){
        const responseTxt = await response.json();
        if(responseTxt.status){
            console.log(responseTxt.message);            
            window.location = "index.html"
        }else{
            console.log(responseTxt.message);
        }
    }else{
        console.log("Internal Server Error");
    }
    
}
