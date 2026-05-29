import "../css/WelcomePage.css";

import {InputText} from 'primereact/inputtext';
import 'primeicons/primeicons.css';
import {useState} from "react";
import {Button} from "primereact/button";


function WelcomePage() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    function registerUser(something){
        something.preventDefault();


        fetch('/users/addUser', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({username, password}),
        }).then(response => response.json())
            .then(data => {
                if (data.result !== undefined){
                    if (data.result === "success") {
                        sessionStorage.setItem("username", username);
                        sessionStorage.setItem("password", password);
                        window.location.href = "/mainPage";
                    } else alert("A user with such name already exists.")
                }
                else alert("Something went wrong with registration.")
            }).catch(error => {
            alert(error);
        })
    }

    function checkUser(something){
        something.preventDefault();

        fetch('/users/checkUser', {
            method: "POST",
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({username, password})
        }).then(response => response.json())
            .then(data => {
            if (data.result !== undefined){
                if (data.result === "success") {
                    sessionStorage.setItem("username", username);
                    sessionStorage.setItem("password", password);
                    window.location.href = "/mainPage";
                } else alert("No such user found.\nPlease, check correctness of your username and password.")
            }
            else alert("Something went wrong with sign-in.")
        }).catch(error => {alert(error)})
    }

    return (
        <div className="WelcomePage">
            <header className="Header">
                Ксения Арбатова, <br/>
                P3233, Вариант 345
            </header>
            <form className="welcomeForm">
                <div className="card flex flex-wrap justify-content-center">
                    <span className="p-input-icon-right">
                        <InputText placeholder="Username" value={username} onChange={(e) => setUsername(e.target.value)}/>
                        <i className="pi pi-user"/>
                    </span>
                    <br/>
                    <span className="p-input-icon-right">
                        <InputText keyfilter={/[^s]/} type="password" placeholder="Password" value={password}
                                        onChange={(e) => setPassword(e.target.value)}/>
                        <i className="pi pi-key"/>
                    </span>
                    <br/>
                    <Button onClick={checkUser}>Sign-in here</Button>
                    <Button onClick={registerUser}>Register here</Button>
                </div>
            </form>
            <div className="footer">
            </div>
        </div>
    );
}

export default WelcomePage;