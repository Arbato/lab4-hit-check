import "../css/MainPage.css";

import {useEffect, useRef, useState} from "react";
import {InputText} from "primereact/inputtext";
import {Slider} from 'primereact/slider';
import {Button} from "primereact/button";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import 'primeicons/primeicons.css';

function MainPage() {
    let [xValue, setX] = useState('0');
    let [yValue, setY] = useState('0');
    let [rValue, setR] = useState('0');

    const [prevXValue, setPrevXValue] = useState('');
    const [prevYValue, setPrevYValue] = useState('');
    const [prevRValue, setPrevRValue] = useState('');

    let [points, setPoints] = useState([]);
    const columns = [
        {field: 'xvalue', header: 'X'},
        {field: 'yvalue', header: 'Y'},
        {field: 'rvalue', header: 'R'},
        {field: 'hitResult', header: 'Hit result'},
        {field: 'requestTime', header: 'Request fired at...'},
        {field: 'executionTime', header: 'Processing time.'},
    ]

    const canvasRef = useRef(null);
    const ctxRef = useRef(null);

    const validateInput = (event, validatePattern) => {
        const target = event.target;

        switch (target.id){
            case "xText":
            case "rText":
                if (target.value < -5) target.value = -5
                if (target.value > 5) target.value = 5
                break;
            case "yText":
                if (target.value < -3) target.value = -3
                if (target.value > 5) target.value = 5
                break;
            default:
                break;
        }

        if (validatePattern) {
            if (target.value.length > 0) {
                switch (target.id){
                    case "xText":
                        setPrevXValue(target.value);
                        break;
                    case "yText":
                        setPrevYValue(target.value);
                        break;
                    case "rText":
                        setPrevRValue(target.value);
                        break;
                    default:
                        break;
                }
            }
            return;
        }

        if (target.value.length > 0) {
            switch (target.id){
                case "xText":
                    target.value = prevXValue;
                    break;
                case "yText":
                    target.value = +prevYValue;
                    break;
                case "rText":
                    target.value = prevRValue;
                    break;
                default:
                    break;
            }
        }
    }

    function getPoints(something){
        something.preventDefault();

        if (sessionStorage.getItem("username") === null ||
            sessionStorage.getItem("password") === null){
            alert("You're not logged.\nRedirecting to sign-in page.");
            window.location.href = "/";
            return;
        }

        fetch("/points/getPoints", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: "{ \"username\": \""+ sessionStorage.getItem("username") +"\", \"password\": \""+ sessionStorage.getItem("password") +"\"}"
        }).then(response => response.json())
            .then(data => {
                if(data.result !== undefined){
                    if (data.result === "success"){
                        setPoints(data.list);
                        points = data.list;
                        drawAll();
                    } else alert("Something went wrong on the server end.")
                }
            })
            .catch(error => alert(error))
    }

    function submitPoint(something){
        something.preventDefault();

        if (sessionStorage.getItem("username") === null ||
            sessionStorage.getItem("password") === null){
            alert("You're not logged.\nRedirecting to sign-in page.");
            window.location.href = "/";
            return;
        }

        fetch("/points/addPoint", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: "{ \"username\": \""+ sessionStorage.getItem("username") +"\", \"password\": \""+ sessionStorage.getItem("password") +"\", \"xValue\": "+ +xValue +", \"yValue\": "+ +yValue +", \"rValue\": "+ +rValue +" }"
        }).then(response => response.json())
            .then(data => {
                if (data.result !== undefined){
                    if (data.result === "success") {
                        getPoints(something);
                    }
                    else alert("Something went wrong.")
                }
            })
            .catch(error => alert(error))
    }

    function deletePoints(something){
        something.preventDefault();

        if (sessionStorage.getItem("username") === null ||
            sessionStorage.getItem("password") === null){
            alert("You're not logged.\nRedirecting to sign-in page.");
            window.location.href = "/";
            return;
        }

        fetch("/points/deletePoints", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: "{ \"username\": \""+ sessionStorage.getItem("username") +"\", \"password\": \""+ sessionStorage.getItem("password") +"\"}"
        }).then(response => response.json())
            .then(data => {
                if (data.result !== undefined){
                    if (data.result === "success") {
                        getPoints(something);
                    }
                    else alert("Something went wrong.")
                }
            })
            .catch(error => alert(error))
    }

    function unAuth(something){
        something.preventDefault();

        if (sessionStorage.getItem("username") === null ||
            sessionStorage.getItem("password") === null){
            alert("You're not logged.\nRedirecting to sign-in page.");
            window.location.href = "/";
            return;
        } else {
            sessionStorage.removeItem("username");
            sessionStorage.removeItem("password");
            alert("You've exited your account.\nRedirecting to sign-in page.");
            window.location.href = "/";
            return;
        }
    }

    function drawAll(){
        drawBasic();
        points.reverse().forEach((point, index) => {
            draw(+(point.xvalue), +(point.yvalue), +(point.rvalue), index);
        })
    }

    function validateBeforeToNow(x, y){
        if (rValue < 0) {

            if (x <= 0 && y <= 0) {
                if (x * x + y * y <= rValue * rValue / 4)
                    return true;
            } else if (x >= 0 && y <= 0) {
                if (x <= -1 * rValue && y >= rValue)
                    return true;
            } else if (x >= 0 && y >= 0) {
                if (y <= -1 * x - rValue)
                    return true;
            }

        } else {

            if (x >= 0 && y >= 0) {
                if (x * x + y * y <= rValue * rValue / 4)
                    return true;
            } else if (x <= 0 && y >= 0) {
                if (x >= -1 * rValue && y <= rValue)
                    return true;
            } else if (x <= 0 && y <= 0) {
                if (y >= -1 * x - rValue)
                    return true;
            }

        }
        return false;
    }

    function draw(x, y, r, index){
        const ctx = ctxRef.current;
        if (Math.abs(y) > (Math.abs(+rValue)*5/4) || Math.abs(x) > (Math.abs(+rValue)*5/4)){
        } else {
            ctx.globalAlpha = 1 / (Math.pow(2, +index - 5));

            if ((r >= 0 && rValue <= 0) || (r <= 0 && rValue >= 0)){
                x *= -1;
                y *= -1;
            }

            if (validateBeforeToNow(x, y)){
                ctx.fillStyle = "rgb(0,66,208)";
            } else {
                ctx.fillStyle = "rgb(236,0,94)";
            }

            if ((r >= 0 && rValue <= 0) || (r <= 0 && rValue >= 0)){
                x *= -1;
                y *= -1;
            }
            ctx.beginPath();
            ctx.moveTo(250 + 200 * x/rValue, 250 + 200 * y/rValue * -1);
            ctx.arc(250 + 200 * x/rValue, 250 + 200 * y/rValue * -1, 5, 0, 2*Math.PI);
            ctx.closePath();
            ctx.fill();
        }
    }

    function drawBasic(){
        const canvas = canvasRef.current;
        const ctx = ctxRef.current;
        ctx.globalAlpha = 1;

        ctx.clearRect(0, 0, canvas.width, canvas.height);

        ctx.font = "bold 20px Arial"

        ctx.fillStyle = "rgba(0,252,209,0.85)";
        ctx.beginPath();
        ctx.moveTo(250, 250);

        //сектор круга
        if (rValue >= 0) ctx.arc(250, 250, 100, -Math.PI/2, 0, false);
        else ctx.arc(250, 250, 100, -Math.PI*3/2, -Math.PI, false);

        //прямоугольник
        if (rValue >= 0) ctx.fillRect(250, 250, -200, -200);
        else ctx.fillRect(250, 250, 200, 200);

        //треугольник
        ctx.moveTo(250,250);
        if (rValue >= 0){
            ctx.lineTo(50,250);
            ctx.lineTo(250,450);
        } else {
            ctx.lineTo(450, 250);
            ctx.lineTo(250, 50);
        }
        ctx.fill();
        ctx.fillStyle = "black";
        ctx.beginPath();

        //линяя x
        ctx.moveTo(250,250);
        ctx.lineTo(500,250);

        //стрелка
        ctx.lineTo(485,235);
        ctx.moveTo(500,250);
        ctx.lineTo(485,265);

        ctx.fillText('X',475,290);
        ctx.moveTo(250,250);
        ctx.lineTo(0,250);

        //значения X
        ctx.moveTo(450,235);
        ctx.lineTo(450,265);
        ctx.fillText(Math.abs(+rValue).toString(),445 - Math.abs(+rValue).toString().length * 5,230);
        ctx.moveTo(350,235);
        ctx.lineTo(350,265);
        ctx.fillText((Math.abs(+rValue)/2).toString(),345 - Math.abs(+rValue).toString().length * 5,230);

        ctx.moveTo(50,235);
        ctx.lineTo(50,265);
        ctx.fillText((-1*Math.abs(+rValue)).toString(),45 - Math.abs(+rValue).toString().length * 5,230);
        ctx.moveTo(150,235);
        ctx.lineTo(150,265);
        ctx.fillText((-1*Math.abs(+rValue)/2).toString(),145 - Math.abs(+rValue).toString().length * 5,230);

        //линяя Y
        ctx.moveTo(250,0);
        ctx.lineTo(250,500);
        //стрелка
        ctx.moveTo(250,0);
        ctx.lineTo(235,15);
        ctx.moveTo(250, 0);
        ctx.lineTo(265, 15);
        ctx.fillText('Y',270,25);

        //значения X
        ctx.moveTo(235,50);
        ctx.lineTo(265,50);
        ctx.fillText(Math.abs(+rValue).toString(),270,57);
        ctx.moveTo(235,150);
        ctx.lineTo(265,150);
        ctx.fillText((Math.abs(+rValue)/2).toString(),270,157);

        ctx.moveTo(235,350);
        ctx.lineTo(265,350);
        ctx.fillText((-1*Math.abs(+rValue)/2).toString(),270,357);
        ctx.moveTo(235,450);
        ctx.lineTo(265,450);
        ctx.fillText((-1*Math.abs(+rValue)).toString(),270,457);

        ctx.closePath();
        ctx.stroke();
    }

    function clickCanvas(event) {
        let bounds = event.target.getBoundingClientRect();
        let left = bounds.left;
        let top = bounds.top;
        let x = event.pageX - left;
        let y = event.pageY - top;
        let cw = event.target.clientWidth;
        let ch = event.target.clientHeight;
        let iw = event.target.width;
        let ih = event.target.height;
        let px = x / cw * iw;
        let py = y / ch * ih;
        console.log("click on " + event.target.tagName + " at pixel (" + px + "," + py + ") mouse pos (" + x + "," + y + ") relative to boundingClientRect at (" + left + "," + top + ") client image size: " + cw + " x " + ch + " natural image size: " + iw + " x " + ih);
        if (+rValue !== 0){
            let x_sent = +((+px - 250)* Math.abs(+rValue) /200).toFixed(5);
            let y_sent = +((+py - 250) * Math.abs(+rValue) / -200).toFixed(5);
            setX(x_sent);
            setY(y_sent);
            xValue = x_sent;
            yValue = y_sent;
            submitPoint(new Event("submit"));
        }
    }

    useEffect(() => {
        const canvas = canvasRef.current;
        if (canvas) {
            ctxRef.current = canvas.getContext('2d');
        }
        getPoints(new Event("submit"));
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    return (
        <div className="MainPage">
            <div className="leftSide">
            <div className="graph">
                <canvas id="graph" ref={canvasRef} width="500px" height="500px" onClick={clickCanvas}/>
            </div>
            <form>

                <span className="p-input-icon-right">
                    <i className="pi pi-arrows-h"/>
                    <InputText id="xText"
                               placeholder="-5 <= x <= 5"
                               value={xValue}
                               onChange={(e) => {
                                   setX(e.target.value);
                                   xValue = e.target.value;
                               }}
                               keyfilter={/^-?(\d+(\.(\d{1,5})?)?)?$/} validateOnly onInput={validateInput}
                               className="w-full"/>
                </span>

                <span className="p-input-icon-right">
                    <i className="pi pi-arrows-v"/>
                    <InputText id="yText"
                               placeholder="-3 <= y <= 5"
                               value={yValue}
                               onChange={(e) => {
                                   setY(e.target.value);
                                   yValue = e.target.value;
                               }}
                               keyfilter={/^-?(\d+(\.(\d{1,5})?)?)?$/} validateOnly onInput={validateInput}
                               className="w-full"/>
                    <Slider id="ySlider"
                            value={+yValue} onChange={(e) => {
                        setY(+e.value);
                        setPrevYValue(+e.value)
                    }}
                            min={-3}
                            max={5}
                            step={0.00005}
                            className="w-full"/>
                </span>

                <span className="p-input-icon-right">
                    <i className="pi pi-arrows-alt"/>
                    <InputText id="rText"
                               placeholder="-5 <= r <= 5"
                               value={rValue}
                               onChange={(e) => {
                                   setR(e.target.value);
                                   rValue = e.target.value;
                                   drawAll()
                               }}
                               keyfilter={/^-?(\d+(\.(\d{1,5})?)?)?$/} validateOnly onInput={validateInput}
                               className="w-full"/>
                </span>
            </form>
            </div>
            <div className="rightSide">
                <DataTable value={points} paginator rows={5}>
                    {columns.map((col,i) =>
                        (<Column key={col.field} field={col.field} header={col.header}/>)
                    )}
                </DataTable>
                <div className="buttons">
                    <Button onClick={submitPoint}>Submit point</Button>
                    {/*<Button onClick={getPoints}>Get points</Button>*/}
                    <Button onClick={deletePoints}>Clear Table</Button>
                    <Button onClick={unAuth}>Exit account</Button>
                </div>
            </div>
        </div>
    );
}

export default MainPage;