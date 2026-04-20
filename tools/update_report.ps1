param(
    [string]$InputDocx,
    [string]$OutputDocx
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.IO.Compression.FileSystem

function New-ParagraphSpec {
    param(
        [string]$Text,
        [string]$Style = '',
        [bool]$PageBreakBefore = $false,
        [bool]$Bold = $false,
        [bool]$Code = $false
    )

    @{
        Text = $Text
        Style = $Style
        PageBreakBefore = $PageBreakBefore
        Bold = $Bold
        Code = $Code
    }
}

function Add-ParagraphNode {
    param(
        [xml]$XmlDoc,
        [System.Xml.XmlElement]$BodyNode,
        [hashtable]$Spec
    )

    $wNs = 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'
    $xmlNs = 'http://www.w3.org/XML/1998/namespace'

    $p = $XmlDoc.CreateElement('w', 'p', $wNs)
    $pPr = $XmlDoc.CreateElement('w', 'pPr', $wNs)

    if ($Spec.Style) {
        $pStyle = $XmlDoc.CreateElement('w', 'pStyle', $wNs)
        $styleVal = $XmlDoc.CreateAttribute('w', 'val', $wNs)
        $styleVal.Value = $Spec.Style
        $pStyle.Attributes.Append($styleVal) | Out-Null
        $pPr.AppendChild($pStyle) | Out-Null
    }

    if ($Spec.PageBreakBefore) {
        $pageBreak = $XmlDoc.CreateElement('w', 'pageBreakBefore', $wNs)
        $pPr.AppendChild($pageBreak) | Out-Null
    }

    $spacing = $XmlDoc.CreateElement('w', 'spacing', $wNs)
    $afterAttr = $XmlDoc.CreateAttribute('w', 'after', $wNs)
    $afterAttr.Value = '120'
    $spacing.Attributes.Append($afterAttr) | Out-Null
    $pPr.AppendChild($spacing) | Out-Null
    $p.AppendChild($pPr) | Out-Null

    $r = $XmlDoc.CreateElement('w', 'r', $wNs)
    if ($Spec.Bold -or $Spec.Code) {
        $rPr = $XmlDoc.CreateElement('w', 'rPr', $wNs)
        if ($Spec.Bold) {
            $b = $XmlDoc.CreateElement('w', 'b', $wNs)
            $rPr.AppendChild($b) | Out-Null
        }

        if ($Spec.Code) {
            $rFonts = $XmlDoc.CreateElement('w', 'rFonts', $wNs)
            foreach ($fontAttrName in @('ascii', 'hAnsi')) {
                $fontAttr = $XmlDoc.CreateAttribute('w', $fontAttrName, $wNs)
                $fontAttr.Value = 'Consolas'
                $rFonts.Attributes.Append($fontAttr) | Out-Null
            }
            $rPr.AppendChild($rFonts) | Out-Null
        }
        $r.AppendChild($rPr) | Out-Null
    }

    $t = $XmlDoc.CreateElement('w', 't', $wNs)
    $spaceAttr = $XmlDoc.CreateAttribute('xml', 'space', $xmlNs)
    $spaceAttr.Value = 'preserve'
    $t.Attributes.Append($spaceAttr) | Out-Null
    $t.InnerText = $Spec.Text
    $r.AppendChild($t) | Out-Null
    $p.AppendChild($r) | Out-Null
    $BodyNode.AppendChild($p) | Out-Null
}

if (-not (Test-Path $InputDocx)) {
    throw "Input report not found: $InputDocx"
}

$tempRoot = Join-Path $env:TEMP ('smartquiz_report_' + [guid]::NewGuid().ToString('N'))
$zipCopy = $tempRoot + '.zip'

Copy-Item $InputDocx $zipCopy -Force
Expand-Archive -LiteralPath $zipCopy -DestinationPath $tempRoot -Force

[xml]$docXml = Get-Content (Join-Path $tempRoot 'word\document.xml')
$bodyNode = $docXml.document.body

$sectPrNode = $null
foreach ($child in @($bodyNode.ChildNodes)) {
    if ($child.LocalName -eq 'sectPr') {
        $sectPrNode = $child.CloneNode($true)
    }
}

while ($bodyNode.HasChildNodes) {
    $bodyNode.RemoveChild($bodyNode.FirstChild) | Out-Null
}

$paragraphData = @'
Title|0|1|0|SMART QUIZ SYSTEM
Subtitle|0|0|0|A PROJECT REPORT
_|0|0|0|Submitted by
_|0|1|0|Noman (23BCA10161)
_|0|1|0|Abhishek Madhwal (23BCA10156)
_|0|1|0|Yashaswi Prashar (23BCA10575)
_|0|0|0|in partial fulfillment for the award of the degree of
_|0|0|0|BACHELOR OF COMPUTER APPLICATIONS
_|0|0|0|Chandigarh University
_|0|0|0|April 2026
Heading1|1|1|0|BONAFIDE CERTIFICATE
_|0|0|0|Certified that this project report titled "Smart Quiz System" is the bonafide work of Noman (23BCA10161), Abhishek Madhwal (23BCA10156), and Yashaswi Prashar (23BCA10575), who carried out the project work in partial fulfillment of the requirements for the degree of Bachelor of Computer Applications at Chandigarh University. The project focuses on the design and implementation of a Java Swing and MySQL based quiz management and participation system.
_|0|0|0|Head of the Department: ____________________
_|0|0|0|Supervisor: ____________________
_|0|0|0|Department: Computer Applications
_|0|0|0|Date of Viva-Voce: ____________________
Heading1|1|1|0|TABLE OF CONTENTS
_|0|0|0|CHAPTER 1. INTRODUCTION
_|0|0|0|1.1 Identification of Client / Need / Relevant Contemporary Issue
_|0|0|0|1.2 Identification of Problem
_|0|0|0|1.3 Identification of Tasks
_|0|0|0|1.4 Timeline
_|0|0|0|1.5 Organization of the Report
_|0|0|0|CHAPTER 2. LITERATURE REVIEW / BACKGROUND STUDY
_|0|0|0|2.1 Timeline of the Reported Problem
_|0|0|0|2.2 Existing Solutions
_|0|0|0|2.3 Bibliometric Analysis
_|0|0|0|2.4 Review Summary
_|0|0|0|2.5 Problem Definition
_|0|0|0|2.6 Goals / Objectives
_|0|0|0|CHAPTER 3. DESIGN FLOW / PROCESS
_|0|0|0|3.1 Evaluation and Selection of Specifications / Features
_|0|0|0|3.2 Design Constraints
_|0|0|0|3.3 Analysis of Features and Finalization Subject to Constraints
_|0|0|0|3.4 Design Flow
_|0|0|0|3.5 Design Selection
_|0|0|0|3.6 Implementation Plan / Methodology
_|0|0|0|CHAPTER 4. RESULTS ANALYSIS AND VALIDATION
_|0|0|0|4.1 Implementation of Solution
_|0|0|0|CHAPTER 5. CONCLUSION AND FUTURE WORK
_|0|0|0|5.1 Conclusion
_|0|0|0|5.2 Future Work
_|0|0|0|REFERENCES
_|0|0|0|APPENDIX
_|0|0|0|USER MANUAL
Heading1|1|1|0|ABSTRACT
_|0|0|0|Smart Quiz System is a desktop based quiz management and participation application developed using Java Swing, JDBC, and MySQL. The project was designed to address the practical need for a structured digital environment in which an administrator can prepare quiz content, maintain question banks, monitor student attempts, and review performance statistics, while students can register, log in, attend quizzes, and submit responses through a guided workflow.
_|0|0|0|The proposed system replaces manual quiz preparation and evaluation with a database driven process. It includes modules for user registration, secure role-based login, question creation and modification, quiz participation, automatic score calculation, result storage, and dashboard-based analysis. The application also supports schema migration and an editable configuration file, which increases portability when the project is shared on another machine.
_|0|0|0|The complete solution demonstrates that a Java desktop application can effectively satisfy the core requirements of small scale academic assessment systems. It improves organization, reduces manual effort, supports result consistency, and provides a polished graphical interface suitable for project demonstration and evaluation.
Heading1|1|1|0|CHAPTER 1. INTRODUCTION
Heading2|0|0|0|1.1 Identification of Client / Need / Relevant Contemporary Issue
_|0|0|0|Educational institutions increasingly rely on digital tools for routine academic activities such as attendance, assignments, and assessments. However, in many small classroom or lab settings, quizzes are still managed manually through notebooks, handwritten sheets, or unstructured spreadsheets. These approaches increase administrative effort, delay evaluation, and make it difficult to maintain reusable question banks or accurate historical records.
_|0|0|0|The contemporary need identified in this project is therefore the development of a structured quiz management system that can be used in a local academic environment without requiring complex server infrastructure. The system should be simple enough for project-level deployment but robust enough to cover core operations such as user management, question management, quiz participation, and result reporting.
_|0|0|0|Smart Quiz System was developed in response to this need. It provides a clear division between administrative tasks and student tasks, which makes the platform suitable for controlled classroom demonstrations, departmental project exhibitions, and mini deployment in lab settings.
Heading2|0|0|0|1.2 Identification of Problem
_|0|0|0|Manual quiz management creates several recurring problems. Teachers or administrators must repeatedly prepare question sets, check answers by hand, and maintain student marks separately. When the number of participants increases, even slightly, the process becomes repetitive and error-prone. There is also no easy way to preserve old questions, update them, or analyze quiz performance across attempts.
_|0|0|0|A second problem is the lack of proper role separation. In a manually maintained or loosely organized digital setup, there is often no secure distinction between the functions of the quiz creator and the quiz participant. This reduces usability and can create confusion during operation.
_|0|0|0|The problem addressed in this project is therefore the design of an integrated quiz platform in which quiz creation, storage, editing, participation, scoring, and result review are all connected through one application with proper user roles and persistent database support.
Heading2|0|0|0|1.3 Identification of Tasks
_|0|0|0|The project work was divided into the following tasks:
_|0|0|0|Requirement analysis and module planning
_|0|0|0|Design of database schema for users, questions, and quiz results
_|0|0|0|Implementation of registration and login screens
_|0|0|0|Development of the admin dashboard and question management module
_|0|0|0|Development of the student dashboard and quiz attempt module
_|0|0|0|Automatic score calculation and result storage
_|0|0|0|Testing, schema migration handling, packaging, and report preparation
Heading2|0|0|0|1.4 Timeline
_|0|0|0|The project followed the timeline below:
_|0|0|0|Week 1-2  Requirement study, project planning, and report format preparation
_|0|0|0|Week 3-4  Database design, login/registration module, and initial UI screens
_|0|0|0|Week 5-6  Admin dashboard, question management, and student quiz flow
_|0|0|0|Week 7     Results analysis, validation, and schema migration improvements
_|0|0|0|Week 8     Packaging, documentation, and final report preparation
Heading2|0|0|0|1.5 Organization of the Report
_|0|0|0|This report is organized into five chapters. Chapter 1 explains the need for the system, the problem being solved, the identified tasks, the timeline followed during development, and the structure of the report. Chapter 2 presents the literature review and discusses the development of quiz management approaches in academic settings. Chapter 3 explains the design flow, implementation choices, constraints, and selected methodology. Chapter 4 documents the implemented solution and validates the working modules of the system. Chapter 5 concludes the report and highlights possible extensions for future work.
Heading1|1|1|0|CHAPTER 2. LITERATURE REVIEW / BACKGROUND STUDY
Heading2|0|0|0|2.1 Timeline of the Reported Problem
_|0|0|0|Assessment systems have evolved significantly over time. In traditional educational environments, quizzes were prepared on paper, distributed manually, and evaluated by the teacher or evaluator after completion. With the adoption of computers in educational institutions, quiz systems gradually moved toward software-assisted and online evaluation environments.
_|0|0|0|Modern learning platforms now support large-scale online examinations, automated grading, and analytics. However, these systems are usually designed for institutional-scale deployment. In contrast, local labs, classroom practice sessions, and academic project demonstrations often require simpler systems that can be run locally with lower setup complexity.
_|0|0|0|This historical transition from manual testing to computer-assisted quiz systems forms the background of the reported problem addressed in this project.
Heading2|0|0|0|2.2 Existing Solutions
_|0|0|0|The major categories of existing solutions are paper-based quizzes, spreadsheet-supported marking systems, online form tools, desktop applications, and full-scale learning management systems.
_|0|0|0|Paper-based quizzes are easy to conduct initially, but they require repeated printing, distribution, checking, and manual entry of marks. Spreadsheet-based systems improve result maintenance but do not provide a complete user experience for quiz participation. Online form tools offer convenience and quick setup, but they rely on internet connectivity and allow limited control over customized workflows. Enterprise learning management systems are comprehensive, but they often include much more complexity than is necessary for a compact academic major project.
_|0|0|0|A Java desktop-based quiz system with a MySQL backend lies between these extremes. It is more structured than manual or spreadsheet approaches and simpler to demonstrate than a full web-based LMS.
Heading2|0|0|0|2.3 Bibliometric Analysis
_|0|0|0|A review of commonly discussed assessment system features shows that educational software is generally evaluated on the basis of usability, speed of evaluation, reliability of stored records, ease of content management, and clarity of access control. Systems that support reusable question banks and automatic result generation are especially valued because they reduce repetitive effort for educators and improve transparency for learners.
_|0|0|0|Desktop systems remain relevant in small or semi-controlled environments because they can function without a public deployment model, can be run directly from a local machine, and are easier to demonstrate during academic review. These observations influenced the architecture and feature prioritization of Smart Quiz System.
Heading2|0|0|0|2.4 Review Summary
_|0|0|0|The review indicates that an effective quiz system should satisfy several essential requirements: persistent storage of users and questions, role separation between administrator and participant, quick score generation, editable question banks, and result reporting that can be interpreted easily. These conclusions directly guided the structure of the present project.
Heading2|0|0|0|2.5 Problem Definition
_|0|0|0|The problem addressed in this project is to build a local desktop application that enables administrators to manage quiz questions and results while allowing students to securely register, log in, attend quizzes, and submit answers for automatic evaluation.
Heading2|0|0|0|2.6 Goals / Objectives
_|0|0|0|The main goals of the project are:
_|0|0|0|To design a desktop quiz management system using Java Swing and MySQL
_|0|0|0|To provide separate modules for admin and student users
_|0|0|0|To support question addition, editing, deletion, and review
_|0|0|0|To calculate quiz scores automatically and store results
_|0|0|0|To present quiz statistics and result summaries through a clear interface
_|0|0|0|To package the system so it can be shared and demonstrated on another machine
Heading1|1|1|0|CHAPTER 3. DESIGN FLOW / PROCESS
Heading2|0|0|0|3.1 Evaluation and Selection of Specifications / Features
_|0|0|0|The selected features were finalized based on project scope, academic feasibility, and practical usefulness. The final system includes registration, role-based login, admin dashboard, live summary cards, question bank management, student quiz attempt flow, score generation, result analysis, schema migration support, and a shareable deployment package.
_|0|0|0|These features were chosen because together they represent the complete life cycle of a small-scale quiz management system: user creation, content creation, content delivery, evaluation, reporting, and portability.
Heading2|0|0|0|3.2 Design Constraints
_|0|0|0|The project was developed under several constraints:
_|0|0|0|It had to remain lightweight and suitable for a desktop-based academic major project
_|0|0|0|The system needed to run with locally available Java and MySQL tools
_|0|0|0|The interface had to be simple enough for demonstration and evaluation
_|0|0|0|The project timeline restricted the inclusion of advanced features such as networked multiplayer sessions or web deployment
Heading2|0|0|0|3.3 Analysis of Features and Finalization Subject to Constraints
_|0|0|0|A Java Swing desktop architecture was selected because it supports event-driven GUI development and can be demonstrated locally without requiring browser deployment. MySQL was selected as the backend because it offers structured relational storage for users, questions, and results. JDBC was chosen as the bridge between the Java application and the database because it is the standard database connectivity mechanism in Java.
_|0|0|0|The final feature set was also shaped by the need to maintain a manageable codebase. Features such as real-time multiplayer participation, teacher-wise analytics, and remote browser access were considered outside the current project scope and were therefore deferred to future work.
Heading2|0|0|0|3.4 Design Flow
_|0|0|0|The overall design flow of the application is:
_|0|0|0|User Registration / Login -> Role Validation -> Admin or Student Dashboard
_|0|0|0|Admin Dashboard -> Question Management / Result Analysis
_|0|0|0|Student Dashboard -> Load Questions -> Attempt Quiz -> Submit -> Store Score in Database
Heading2|0|0|0|3.5 Design Selection
_|0|0|0|A local desktop design was selected over a web-based design because it is easier to implement, test, and demonstrate within the current project scope. The architecture avoids dependency on a hosted server while still delivering a professional workflow.
_|0|0|0|The final design also supports schema migration and local configuration through an app.properties file, which improves portability when the application is shared with another user or demonstrated on a different system.
Heading2|0|0|0|3.6 Implementation Plan / Methodology
_|0|0|0|The implementation methodology followed these stages:
_|0|0|0|UI design for login, registration, admin, student, question, and result screens
_|0|0|0|Database schema creation for users, questions, and quiz_results tables
_|0|0|0|Coding of authentication and role-based navigation
_|0|0|0|Coding of quiz administration and participation modules
_|0|0|0|Validation of result storage, dashboard statistics, and schema migration
_|0|0|0|Packaging of the project into a shareable ZIP bundle with setup instructions
Heading1|1|1|0|CHAPTER 4. RESULTS ANALYSIS AND VALIDATION
Heading2|0|0|0|4.1 Implementation of Solution
_|0|0|0|The project was implemented using Java for application logic, Swing for graphical user interface design, JDBC for database communication, and MySQL for backend storage. The interface layer was designed to provide an intuitive flow for both admin and student users. The persistence layer was implemented through relational tables and SQL queries, while helper logic was added to handle password hashing, schema migration, and shareable setup.
_|0|0|0|The final solution contains the following major modules:
_|0|0|0|Module 1: Authentication system for registration and login
_|0|0|0|Module 2: Admin dashboard with live statistics
_|0|0|0|Module 3: Question bank with add, edit, view, and delete operations
_|0|0|0|Module 4: Student dashboard with quiz attempt flow and progress tracking
_|0|0|0|Module 5: Result reporting screen with pass rate, average score, and latest attempt summary
_|0|0|0|Module 6: Shareable package with JAR, SQL export, and editable app.properties configuration
_|0|1|0|Tool / Technology Summary:
_|0|0|0|Java        Core programming language for the application
_|0|0|0|Swing       GUI development for desktop screens
_|0|0|0|JDBC        Connectivity between Java application and MySQL
_|0|0|0|MySQL       Storage of users, questions, and quiz results
_|0|0|0|PowerShell  Packaging and report preparation support
_|0|0|0|Validation of the project was done by testing the complete workflow end to end. New users can register and log in, administrators can manage the question bank, students can attend the quiz and submit answers, and the results are stored and reflected in the reporting dashboard.
_|0|0|0|The system was also validated against older database table structures. Existing question tables with earlier column names were migrated to the current schema, and existing user records were enhanced with password hash support. This made the final application more reliable and practical than a one-version-only prototype.
_|0|0|0|The successful execution of all major modules confirms that the project objective was achieved. The system does not merely display static screens; it performs complete role-based quiz operations backed by persistent data storage.
_|0|0|0|Figure 4.1: Login and Registration Module
_|0|0|0|Figure 4.2: Admin Dashboard with Live Statistics
_|0|0|0|Figure 4.3: Student Quiz Participation Screen
_|0|0|0|Figure 4.4: Result Analysis Dashboard
Heading1|1|1|0|CHAPTER 5. CONCLUSION AND FUTURE WORK
Heading2|0|0|0|5.1 Conclusion
_|0|0|0|Smart Quiz System successfully demonstrates how a desktop-based application can digitize quiz management for small academic environments. The project integrates user authentication, database-backed question storage, quiz participation, automated score generation, and results reporting in one coherent system.
_|0|0|0|The project fulfills its academic goals by solving a real operational problem using appropriate technologies and a clear modular design. It also goes beyond a simple prototype by including role separation, polished interface design, database migration support, configurable deployment, and a shareable package for demonstration on another machine.
_|0|0|0|Therefore, the system can be considered a complete and meaningful BCA major project that combines software design, database management, desktop application development, and usability considerations.
Heading2|0|0|0|5.2 Future Work
_|0|0|0|The following improvements can be considered in future versions:
_|0|0|0|Add timer-based quizzes and random question shuffling
_|0|0|0|Support multiple quiz categories and difficulty levels
_|0|0|0|Generate downloadable score reports for students
_|0|0|0|Introduce stronger production-grade password hashing such as BCrypt
_|0|0|0|Convert the application into a web-based system for remote multi-user access
Heading1|1|1|0|REFERENCES
_|0|0|0|Oracle Java Documentation
_|0|0|0|MySQL 8.0 Documentation
_|0|0|0|JDBC API Documentation
_|0|0|0|Java Swing GUI Documentation
_|0|0|0|General studies on computer-based testing and quiz management systems
Heading1|1|1|0|APPENDIX
Heading2|0|0|0|1. Plagiarism Report
_|0|0|0|Plagiarism report can be attached separately as per institutional guidelines.
Heading2|0|0|0|2. Code Snippets
_|0|1|0|Database Connection:
_|0|0|1|Connection con = DriverManager.getConnection(getDbUrl(), getDbUser(), getDbPassword());
_|0|1|0|Question Insert:
_|0|0|1|PreparedStatement ps = con.prepareStatement("INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option) VALUES (?, ?, ?, ?, ?, ?)");
_|0|1|0|Quiz Result Insert:
_|0|0|1|PreparedStatement ps = con.prepareStatement("INSERT INTO quiz_results (student_email, score, total_questions) VALUES (?, ?, ?)");
_|0|1|0|Password Hashing:
_|0|0|1|String hashedPassword = PasswordUtils.hashPassword(password);
Heading2|0|0|0|3. Design Checklist
_|0|0|0|Problem clearly defined
_|0|0|0|Role-based workflow implemented
_|0|0|0|Database schema created and migrated
_|0|0|0|Question bank with CRUD operations implemented
_|0|0|0|Student quiz flow completed
_|0|0|0|Results analysis implemented
_|0|0|0|Shareable package prepared
Heading1|1|1|0|USER MANUAL
Heading2|0|0|0|Steps to Run the Project
_|0|0|0|1. Install Java JDK or JRE on the system.
_|0|0|0|2. Install MySQL Server and make sure the MySQL command-line client is available.
_|0|0|0|3. Open the shared project package and run setup-database.bat to import the smartquiz database.
_|0|0|0|4. Open app.properties and update database host, port, username, or password if required.
_|0|0|0|5. Run run-smartquiz.bat to launch the application.
_|0|0|0|6. Log in as admin to manage questions or as student to attend the quiz.
Heading2|0|0|0|Notes
_|0|0|0|The project is designed for local desktop usage. For remote multi-user access, it should be extended into a web-based deployment in future work. Screenshots of the login screen, admin dashboard, question bank, student dashboard, and result dashboard can be inserted later in this report if image-based submission is required by the department.
'@

$paragraphs = foreach ($line in ($paragraphData -split "`r?`n")) {
    if ([string]::IsNullOrWhiteSpace($line)) {
        continue
    }

    $parts = $line.Split('|', 5)
    $style = if ($parts[0] -eq '_') { '' } else { $parts[0] }
    New-ParagraphSpec -Text $parts[4] -Style $style -PageBreakBefore ([bool][int]$parts[1]) -Bold ([bool][int]$parts[2]) -Code ([bool][int]$parts[3])
}

foreach ($spec in $paragraphs) {
    Add-ParagraphNode -XmlDoc $docXml -BodyNode $bodyNode -Spec $spec
}

if ($sectPrNode -ne $null) {
    $bodyNode.AppendChild($docXml.ImportNode($sectPrNode, $true)) | Out-Null
}

$documentXmlPath = Join-Path $tempRoot 'word\document.xml'
$docXml.Save($documentXmlPath)

$coreXmlPath = Join-Path $tempRoot 'docProps\core.xml'
if (Test-Path $coreXmlPath) {
    [xml]$coreXml = Get-Content $coreXmlPath
    $nsManager = New-Object System.Xml.XmlNamespaceManager($coreXml.NameTable)
    $nsManager.AddNamespace('dc', 'http://purl.org/dc/elements/1.1/')

    $titleNode = $coreXml.SelectSingleNode('//dc:title', $nsManager)
    if ($titleNode -ne $null) {
        $titleNode.InnerText = 'Smart Quiz System Project Report'
    }

    $creatorNode = $coreXml.SelectSingleNode('//dc:creator', $nsManager)
    if ($creatorNode -ne $null) {
        $creatorNode.InnerText = 'Noman, Abhishek Madhwal, Yashaswi Prashar'
    }

    $coreXml.Save($coreXmlPath)
}

if (Test-Path $OutputDocx) {
    Remove-Item $OutputDocx -Force
}

[System.IO.Compression.ZipFile]::CreateFromDirectory($tempRoot, $OutputDocx)

Remove-Item $zipCopy -Force
Remove-Item $tempRoot -Recurse -Force
