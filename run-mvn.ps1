$mvnVersion = "3.9.6"
$mvnDir = "$PSScriptRoot\apache-maven-$mvnVersion"
$mvnCmd = "$mvnDir\bin\mvn.cmd"

if (-not (Test-Path $mvnDir)) {
    Write-Host "Downloading Maven $mvnVersion..."
    $url = "https://archive.apache.org/dist/maven/maven-3/$mvnVersion/binaries/apache-maven-$mvnVersion-bin.zip"
    $zipPath = "$PSScriptRoot\maven-download.zip"
    
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $url -OutFile $zipPath -UseBasicParsing
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $zipPath -DestinationPath $PSScriptRoot -Force
    Remove-Item $zipPath
}

& $mvnCmd $args
