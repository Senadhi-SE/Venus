

async function signIn() {
    const email = document.getElementById("user_email").value;
    const pwd = document.getElementById("user_pwd").value;

    const user = {
        email: email,
        pwd: pwd
    };

    const json = JSON.stringify(user);

    const response = await fetch("SignInController", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: json
    });

    if (response.ok) {
        console.log("request processesd successfully");
        const responseTxt = await response.json();
        if (responseTxt.status){
            window.location = "verify-account.html";
        }else{
            console.log(responseTxt.message);
        }
    } else {
        console.log("server side error");
    }

}
