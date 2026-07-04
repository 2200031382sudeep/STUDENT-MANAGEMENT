let selectedInput="";

async function openSearch(inputId,url){

selectedInput=inputId;

document.getElementById(
"searchModal").style.display="block";

let response=await fetch(url);

let data=await response.json();

let html="";

data.forEach(item=>{

html+=`

<tr onclick="selectValue('${item.id}')">

<td>${item.id}</td>

<td>${JSON.stringify(item)}</td>

</tr>

`;

});

document.getElementById(
"searchBody").innerHTML=html;

}

function selectValue(value){

document.getElementById(
selectedInput).value=value;

closeSearch();

}

function closeSearch(){

document.getElementById(
"searchModal").style.display="none";

}