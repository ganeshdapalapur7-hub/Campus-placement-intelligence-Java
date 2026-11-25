const API = '/api';
const $ = (s, root=document) => root.querySelector(s);
const $$ = (s, root=document) => [...root.querySelectorAll(s)];
const state = { token: localStorage.getItem('campusOsToken') || '', user: null, students: [], myStudent: null, companies: [], drives: [], applications: [], intelligence: null, view: 'overview', modal: null, editingDriveId: null };
const palette = ['#e9efff','#f0edff','#e8f7ef','#fff0e6','#e8f4f7'];
const initials = name => (name||'NA').split(' ').map(x=>x[0]).slice(0,2).join('').toUpperCase();
const money = value => `₹${Number(value||0).toFixed(1)} LPA`;
const dateShort = value => value ? new Date(value+'T00:00:00').toLocaleDateString('en-IN',{day:'2-digit',month:'short'}) : '—';
const esc = value => String(value??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const isAdmin = () => state.user?.role === 'ADMIN';
const isStudent = () => state.user?.role === 'STUDENT';
const isRecruiter = () => state.user?.role === 'RECRUITER';

async function api(path, options={}) {
  const headers = new Headers(options.headers || {});
  if (!headers.has('Content-Type') && options.body) headers.set('Content-Type','application/json');
  if (state.token) headers.set('Authorization', `Bearer ${state.token}`);
  const response = await fetch(API+path, {...options, headers});
  if (response.status === 204) return null;
  const text = await response.text(); let body={};
  try { body=text?JSON.parse(text):{}; } catch { body={message:text}; }
  if (!response.ok) {
    const message = body.message || body.error || `Request failed (${response.status})`;
    if (response.status === 401 && path !== '/auth/login') forceLogout(message);
    throw new Error(message);
  }
  return body;
}
function toast(message){const el=$('#toast');if(!el)return;el.textContent=message;el.classList.add('show');clearTimeout(toast.timer);toast.timer=setTimeout(()=>el.classList.remove('show'),3400);}
function showLogin(message=''){$('#loginScreen').classList.remove('hidden');$('#appShell').hidden=true;$('#loginError').textContent=message;}
function forceLogout(message='Your session has expired. Please sign in again.') { state.token='';state.user=null;localStorage.removeItem('campusOsToken');showLogin(message); }
function applyRoleVisibility(){
  const role=state.user?.role;
  $$('[data-roles]').forEach(el=>{const allowed=(el.dataset.roles||'').split(',').map(x=>x.trim());el.classList.toggle('role-hidden',!allowed.includes(role));});
  $('#profileName').textContent=state.user?.fullName||'Campus user';$('#profileRole').textContent=(role||'USER')+' · Secure workspace';
  $('#profileInitials').textContent=initials(state.user?.fullName);$('#topAvatar').textContent=initials(state.user?.fullName);$('#rolePill').textContent=role||'USER';
  $('#page-title').innerHTML = role==='ADMIN' ? 'Good morning, administrator <span>✦</span>' : role==='RECRUITER' ? 'Recruitment workspace <span>✦</span>' : 'Your placement journey <span>✦</span>';
  $('#page-subtitle').textContent=role==='ADMIN'?'Manage your campus placement ecosystem with complete control.':role==='RECRUITER'?'Review opportunities and monitor applicants for your company.':'Explore eligible opportunities and track your applications.';
  $('#quickAddBtn').classList.toggle('role-hidden',role==='STUDENT');
  $('#quickAddBtn').innerHTML=role==='RECRUITER'?'＋ <span>Create drive</span>':'＋ <span>Add student</span>';
  $('#quickAddBtn').onclick=()=>openModal(role==='RECRUITER'?'drive':'student');
  $('#applicationAccessHint').textContent=role==='STUDENT'?'You can view your own application status. Only administrators can change stages.':role==='RECRUITER'?'Read-only applicant view for your company. Stage changes are administrator-only.':'Only administrators can change application stages.';
  if(role==='STUDENT') $('#view-intelligence').querySelector('.intelligence-hero p').textContent='Explore job recommendations generated from your skills, branch and CGPA.';
}
function go(view){
  const allowed={ADMIN:['overview','students','companies','drives','applications','intelligence'],RECRUITER:['overview','companies','drives','applications'],STUDENT:['overview','my-profile','my-matches','companies','drives','applications']};
  if(!allowed[state.user?.role]?.includes(view)){toast('Your account does not have access to this section.');return;}
  state.view=view;$$('.view').forEach(v=>v.classList.toggle('active',v.id===`view-${view}`));$$('.nav-link').forEach(b=>b.classList.toggle('active',b.dataset.view===view));
  $('#crumb-title').textContent=({overview:'Overview',students:'Students','my-profile':'My profile','my-matches':'Skill matches',companies:'Companies',drives:'Placement drives',applications:'Applications',intelligence:'Skill intelligence'})[view];$('#sidebar').classList.remove('open');
  if(view==='students')renderStudents();if(view==='my-profile')renderMyProfile();if(view==='my-matches')loadStudentMatches();if(view==='companies')renderCompanies();if(view==='drives')renderDrives();if(view==='applications')renderApplications();if(view==='intelligence')loadIntelligence();
}
async function loadAll(){
  try{
    const tasks=[api('/dashboard/summary'),api('/companies'),api('/drives'),api('/applications')];
    if(isAdmin())tasks.push(api('/students'),api('/intelligence/overview'));
    if(isStudent())tasks.push(api('/students/me'));
    const result=await Promise.all(tasks);const [summary,companies,drives,applications]=result;
    state.companies=companies;state.drives=drives;state.applications=applications;
    if(isAdmin()){state.students=result[4];state.intelligence=result[5];}else if(isStudent()){state.students=[];state.myStudent=result[4];state.intelligence=null;}else{state.students=[];state.intelligence=null;}
    renderDashboard(summary,state.intelligence);
    $('#nav-students').textContent=isAdmin()?state.students.length:'';
    if(state.view==='students')renderStudents();if(state.view==='my-profile')renderMyProfile();if(state.view==='companies')renderCompanies();if(state.view==='drives')renderDrives();if(state.view==='applications')renderApplications();
  }catch(e){toast(`Could not load workspace: ${e.message}`);console.error(e);}
}
function renderDashboard(s,intel){
  $('#kpi-students').textContent=s.totalStudents??'—';$('#kpi-companies').textContent=s.totalCompanies??'—';$('#kpi-drives').textContent=s.activeDrives??'—';$('#kpi-offers').textContent=s.offers??'—';$('#placement-rate').textContent=`${s.placementRate??0}% placement`;
  const order=['Applied','Shortlisted','Interview','Offered'];const values=order.map(x=>[x,Number(s.applicationFunnel?.[x]||0)]);const max=Math.max(1,...values.map(v=>v[1]));$('#funnelChart').innerHTML=values.map(([name,count],i)=>`<div class="funnel-row"><span class="funnel-name">${name}</span><div class="funnel-track"><div class="funnel-fill" style="width:${Math.max(3,count/max*100)}%;background:${['#6090f5','#9a83ee','#f0a16c','#a8d45e'][i]}"></div></div><b class="funnel-count">${count}</b></div>`).join('');
  if(intel){renderSkillBars($('#skillBars'),intel.topSkills);}else{$('#skillBars').innerHTML='<div class="empty-state">Skill intelligence is available to administrators.</div>';}
  $('#drivePreview').innerHTML=state.drives.slice(0,4).map((d,i)=>`<article class="drive-mini"><div class="company-symbol" style="background:${palette[i%5]}">${initials(d.company)}</div><h4>${esc(d.title)}</h4><div class="company-name">${esc(d.company)} · ${esc(d.role)}</div><div class="drive-mini-foot"><span class="salary">${money(d.packageLpa)}</span><span class="deadline">Due ${dateShort(d.deadline)}</span></div></article>`).join('')||'<div class="empty-state">No placement drives available.</div>';
}
function renderSkillBars(root,skills){if(!root)return;if(!skills?.length){root.innerHTML='<div class="empty-state">No skill requirements yet.</div>';return;}const max=Math.max(...skills.map(x=>x.demand),1);root.innerHTML=skills.slice(0,7).map(x=>`<div class="skill-row"><span>${esc(x.skill)}</span><div class="skill-track"><i style="width:${Math.max(8,x.demand/max*100)}%"></i></div><b>${x.demand}</b></div>`).join('');}
function renderStudents(){const q=($('#studentSearch')?.value||'').toLowerCase();const rows=state.students.filter(s=>(s.name+' '+s.email+' '+s.branch).toLowerCase().includes(q));$('#studentCount').textContent=`${rows.length} profiles`;$('#studentsTable').innerHTML=rows.map(s=>`<tr><td><div class="student-cell"><div class="avatar" style="background:${palette[s.id%palette.length]};color:#536b9a">${initials(s.name)}</div><div><b>${esc(s.name)}</b><small>${esc(s.email)}</small></div></div></td><td><span class="branch-pill">${esc(s.branch)}</span></td><td><b>${Number(s.cgpa).toFixed(1)}</b></td><td>${s.graduationYear}</td><td>${s.skills.slice(0,3).map(x=>`<span class="tag">${esc(x)}</span>`).join(' ')}${s.skills.length>3?` <span class="tag">+${s.skills.length-3}</span>`:''}</td><td><div class="score-wrap"><span>${s.resumeScore}%</span><div class="score-track"><i style="width:${s.resumeScore}%"></i></div></div></td><td><span class="status-pill ${s.verified?'active':'upcoming'}">${s.verified?'Verified':'Pending'}</span></td><td><button class="row-action danger-action" data-delete-student="${s.id}" title="Soft delete student">⌫</button></td></tr>`).join('')||'<tr><td colspan="8" class="empty-cell">No matching student profiles.</td></tr>';}
async function setCompanyApproval(id,status){try{await api(`/companies/${id}/approval`,{method:'PATCH',body:JSON.stringify({status})});toast(`Company ${status.toLowerCase()}.`);await loadAll();}catch(e){toast(e.message);}}
function renderCompanies(){
  const toolbar=$('#view-companies .view-toolbar .toolbar-actions');
  if(isRecruiter()&&toolbar&&!toolbar.querySelector('[data-modal="companyProfile"]'))toolbar.insertAdjacentHTML('afterbegin','<button class="btn btn-primary" data-modal="companyProfile">Edit company profile</button>');
  const colors=['#eaf0ff','#f2edff','#e6f7ef','#fff0e6','#e9f4f6'];
  $('#companyGrid').innerHTML=state.companies.map((c,i)=>{
    const status=c.approvalStatus||'APPROVED';
    const statusClass=status==='APPROVED'?'active':status==='REJECTED'?'closed':'upcoming';
    const approvalActions=isAdmin()?'<div class="drive-actions">'+(status!=='APPROVED'?'<button class="btn btn-primary btn-small" data-company-approval="'+c.id+'" data-approval-status="APPROVED">Approve</button>':'')+(status!=='REJECTED'?'<button class="btn btn-quiet btn-small" data-company-approval="'+c.id+'" data-approval-status="REJECTED">Reject</button>':'')+'</div>':'';
    return '<article class="company-card"><div class="company-card-top"><div class="company-symbol" style="background:'+colors[i%colors.length]+'">'+initials(c.name)+'</div><span class="status-pill '+statusClass+'">'+status+'</span>'+(isAdmin()?'<button class="row-action danger-action" data-delete-company="'+c.id+'" title="Soft delete company">×</button>':'')+'</div><h3>'+esc(c.name)+'</h3><p>'+esc(c.description||'Recruitment partner')+'</p><div class="company-meta"><span class="tag">'+esc(c.industry)+'</span><span class="tag">'+esc(c.location)+'</span></div>'+approvalActions+'</article>';
  }).join('')||'<div class="empty-state">No companies available.</div>';
}
function renderDrives(){
  $('#driveGrid').innerHTML=state.drives.map(d=>`<article class="drive-card"><div class="drive-card-top"><div class="company-symbol">${initials(d.company)}</div><span class="status-pill ${d.status==='OPEN'?'active':'upcoming'}">${d.status}</span></div><h3>${esc(d.title)}</h3><p>${esc(d.company)} · ${esc(d.role)}</p><div class="salary">${money(d.packageLpa)}</div><div class="drive-meta"><span>◉ Min CGPA ${d.minCgpa}</span><span>◷ Due ${dateShort(d.deadline)}</span></div><div class="drive-skills">${d.requiredSkills.slice(0,5).map(x=>`<span class="tag">${esc(x)}</span>`).join('')}</div><div class="drive-actions">${isStudent()&&d.status==='OPEN'?`<button class="btn btn-primary btn-small" data-apply-drive="${d.id}">Apply now →</button>`:''}${isAdmin()||isRecruiter()?`<button class="btn btn-quiet btn-small" data-edit-drive="${d.id}">Edit drive</button>`:''}${isAdmin()?`<button class="row-action danger-action" data-delete-drive="${d.id}" title="Soft delete drive">⌫</button>`:''}</div></article>`).join('')||'<div class="empty-state">No drives available.</div>';
}
function renderApplications(){const q=($('#applicationSearch')?.value||'').toLowerCase();const rows=state.applications.filter(a=>(a.student+' '+a.company+' '+a.role+' '+a.drive).toLowerCase().includes(q));$('#applicationCount').textContent=`${rows.length} applications`;$('#applicationsTable').innerHTML=rows.map(a=>`<tr><td><div class="student-cell"><div class="avatar avatar-violet">${initials(a.student)}</div><div><b>${esc(a.student)}</b><small>${esc(a.email)}</small></div></div></td><td><b>${esc(a.role)}</b><small style="display:block;color:#98a3b3;margin-top:3px">${esc(a.drive)}</small></td><td>${esc(a.company)}</td><td>${new Date(a.appliedAt).toLocaleDateString('en-IN',{day:'2-digit',month:'short',year:'numeric'})}</td><td><span class="status-pill ${a.status==='OFFERED'?'active':a.status==='REJECTED'?'closed':'upcoming'}">${a.status}</span></td><td>${isAdmin()?`<select class="form-control status-select" data-status-id="${a.id}" style="width:150px;padding:6px"><option value="">Update stage…</option>${nextStatuses(a.status).map(x=>`<option value="${x}">${x}</option>`).join('')}</select>`:'<span class="read-only-label">Read only</span>'}</td></tr>`).join('')||'<tr><td colspan="6" class="empty-cell">No applications found.</td></tr>';}
async function loadStudentMatches(){const root=$('#studentRecommendations');root.innerHTML='<div class="chart-loading">Calculating matches...</div>';try{const matches=await api('/intelligence/recommendations/me');root.innerHTML=matches.slice(0,8).map(r=>`<article class="recommendation"><div class="recommendation-head"><div><b>${esc(r.drive)}</b><small>${esc(r.company)} · ${esc(r.role)} · ${money(r.packageLpa)}</small></div><span class="match-score">${r.matchScore}%</span></div><small>${esc(r.eligibility)} · Deadline ${dateShort(r.deadline)}</small><div class="gap-tags">${r.missingSkills.length?r.missingSkills.map(x=>`<span class="tag">Need: ${esc(x)}</span>`).join(''):'<span class="tag" style="background:#eaf7ed;color:#5b9c73">No skill gaps detected</span>'}</div></article>`).join('')||'<div class="empty-state">No approved open drives match your profile yet.</div>';}catch(e){root.innerHTML=`<div class="empty-state">${esc(e.message)}</div>`;}}
async function exportApplications(){try{const response=await fetch('/api/admin/reports/applications.csv',{headers:{Authorization:`Bearer ${state.token}`}});if(response.status===401){forceLogout();return;}if(!response.ok){const body=await response.json().catch(()=>({}));throw new Error(body.message||'Could not export applications.');}const blob=await response.blob();const url=URL.createObjectURL(blob);const link=document.createElement('a');link.href=url;link.download='placement-applications.csv';document.body.appendChild(link);link.click();link.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);}catch(e){toast(e.message);}}
function renderMyProfile(){const s=state.myStudent;if(!s)return;$('#myProfileName').value=s.name||'';$('#myProfileEmail').value=s.email||'';$('#myProfileBranch').value=s.branch||'';$('#myProfileCgpa').value=s.cgpa??'';$('#myProfileSkills').value=(s.skills||[]).join(', ');}
function nextStatuses(status){return ({APPLIED:['SHORTLISTED','REJECTED'],SHORTLISTED:['INTERVIEW','REJECTED'],INTERVIEW:['OFFERED','REJECTED'],OFFERED:[],REJECTED:[]})[status]||[];}
async function loadIntelligence(){if(!isAdmin())return;try{const intel=state.intelligence||await api('/intelligence/overview');state.intelligence=intel;$('#intel-students').textContent=intel.studentsAnalysed;$('#intel-resume').textContent=`${intel.averageResumeScore}%`;$('#intel-skills').textContent=intel.topSkills.length;renderSkillBars($('#intelSkillBars'),intel.topSkills);$('#matchStudent').innerHTML='<option value="">Select student…</option>'+state.students.map(s=>`<option value="${s.id}">${esc(s.name)} · ${esc(s.branch)} · ${s.cgpa} CGPA</option>`).join('');}catch(e){toast(e.message);}}
async function showRecommendations(id){if(!id){$('#recommendations').innerHTML='<div class="empty-state">Select a student to generate explainable recommendations.</div>';return;}try{const list=await api(`/intelligence/recommendations/${id}`);renderRecommendations(list);}catch(e){toast(e.message);}}
function renderRecommendations(list){$('#recommendations').innerHTML=list.slice(0,5).map(r=>`<div class="recommendation"><div class="recommendation-head"><div><b>${esc(r.drive)}</b><small>${esc(r.company)} · ${esc(r.role)} · ${money(r.packageLpa)}</small></div><span class="match-score">${r.matchScore}%</span></div><small>${esc(r.eligibility)} · Deadline ${dateShort(r.deadline)}</small><div class="gap-tags">${r.missingSkills.length?r.missingSkills.map(x=>`<span class="tag">Need: ${esc(x)}</span>`).join(''):'<span class="tag" style="background:#eaf7ed;color:#5b9c73">No skill gaps detected</span>'}</div></div>`).join('')||'<div class="empty-state">No open drives to recommend.</div>';}

function field(name,label,type='text',opts={}){const full=opts.full?' full':'';let input='';if(type==='select'){input=`<select name="${name}" ${opts.required===false?'':'required'}>${opts.options.map(o=>`<option value="${esc(o.value)}">${esc(o.label)}</option>`).join('')}</select>`;}else if(type==='textarea'){input=`<textarea name="${name}" ${opts.required?'required':''} placeholder="${opts.placeholder||''}"></textarea>`;}else{input=`<input name="${name}" type="${type}" ${opts.required===false?'':'required'} ${opts.min!==undefined?`min="${opts.min}"`:''} ${opts.max!==undefined?`max="${opts.max}"`:''} ${opts.step?`step="${opts.step}"`:''} placeholder="${opts.placeholder||''}" value="${opts.value||''}">`;}return `<div class="field${full}"><label>${label}</label>${input}</div>`;}
function openModal(type, recordId=null){
  if(type==='student'&&!isAdmin()||type==='company'&&!isAdmin()||type==='recruiter'&&!isAdmin()||type==='companyProfile'&&!isRecruiter()||type==='drive'&&!(isAdmin()||isRecruiter())){toast('Your role cannot perform this action.');return;}
  state.modal=type;state.editingDriveId=type==='drive'&&recordId?Number(recordId):null;
  const editingDrive=state.editingDriveId?state.drives.find(d=>d.id===state.editingDriveId):null;
  const title={student:'Add student + login',company:'Add partner company',drive:editingDrive?'Edit placement drive':'Create placement drive',recruiter:'Create recruiter login'}[type];$('#modalTitle').textContent=title;$('#modalSubmit').innerHTML=editingDrive?'Update drive <span>→</span>':'Save record <span>→</span>';let html='';
  if(type==='student'){html=field('name','Full name')+field('email','College email','email')+field('initialPassword','Temporary login password','password',{placeholder:'At least 10 characters'})+field('branch','Branch','select',{options:['CSE','ISE','ECE','EEE','AIML','ME','CIVIL'].map(x=>({value:x,label:x}))})+field('cgpa','CGPA','number',{min:0,max:10,step:.1,placeholder:'8.2'})+field('graduationYear','Graduation year','number',{min:2024,max:2040,value:2027})+field('resumeScore','Resume score (0–100)','number',{min:0,max:100,value:70})+field('skills','Skills (comma separated)','textarea',{full:true,placeholder:'Java, Spring Boot, SQL, Git'})+field('verified','Profile status','select',{options:[{value:'true',label:'Verified'},{value:'false',label:'Pending verification'}]});}
  if(type==='company'){html=field('name','Company name')+field('industry','Industry')+field('location','Location')+field('website','Website','url',{required:false,placeholder:'https://example.com'})+field('description','Description','textarea',{full:true,required:false});}
  if(type==='companyProfile'){html=field('name','Company name')+field('industry','Industry')+field('location','Location')+field('website','Website','url',{required:false,placeholder:'https://example.com'})+field('description','Description','textarea',{full:true,required:false});const c=state.companies[0];if(c){const form=$('#modalForm');for(const key of ['name','industry','location','website','description'])form.elements.namedItem(key).value=c[key]||'';}$('#modalTitle').textContent='Edit company profile';$('#modalSubmit').textContent='Save changes';}
  if(type==='drive'){const companies=state.companies.filter(c=>isAdmin()||c.id===state.user.companyId);html=field('title','Drive title','text',{full:true})+field('companyId','Company','select',{options:companies.map(c=>({value:c.id,label:c.name}))})+field('role','Role')+field('packageLpa','Package (LPA)','number',{min:.1,step:.1,placeholder:'8.5'})+field('minCgpa','Minimum CGPA','number',{min:0,max:10,step:.1,placeholder:'7.0'})+field('deadline','Application deadline','date')+field('eligibleBranches','Eligible branches (comma separated)','text',{full:true,placeholder:'CSE, ISE, ECE'})+field('requiredSkills','Required skills (comma separated)','text',{full:true,placeholder:'Java, Spring Boot, SQL, Git'})+field('description','Description','textarea',{full:true,required:false});}
  if(type==='recruiter'){html=field('fullName','Recruiter full name')+field('email','Work email','email')+field('password','Temporary password','password',{placeholder:'At least 10 characters'})+field('companyId','Linked company','select',{options:state.companies.map(c=>({value:c.id,label:c.name}))});}
  $('#modalFields').innerHTML=html;
  if(editingDrive){const form=$('#modalForm');form.elements.namedItem('title').value=editingDrive.title;form.elements.namedItem('companyId').value=editingDrive.companyId;form.elements.namedItem('role').value=editingDrive.role;form.elements.namedItem('packageLpa').value=editingDrive.packageLpa;form.elements.namedItem('minCgpa').value=editingDrive.minCgpa;form.elements.namedItem('deadline').value=editingDrive.deadline;form.elements.namedItem('eligibleBranches').value=editingDrive.eligibleBranches.join(', ');form.elements.namedItem('requiredSkills').value=editingDrive.requiredSkills.join(', ');form.elements.namedItem('description').value=editingDrive.description||'';}
  $('#modalBackdrop').classList.add('open');
}
function closeModal(){$('#modalBackdrop').classList.remove('open');$('#modalForm').reset();state.modal=null;state.editingDriveId=null;$('#modalSubmit').innerHTML='Save record <span>→</span>';}
async function submitModal(event){event.preventDefault();const data=Object.fromEntries(new FormData(event.target).entries());try{let path,body,method='POST';
  if(state.modal==='student'){path='/students';body={...data,cgpa:Number(data.cgpa),graduationYear:Number(data.graduationYear),resumeScore:Number(data.resumeScore),verified:data.verified==='true',skills:data.skills.split(',').map(x=>x.trim()).filter(Boolean)};}
  if(state.modal==='company'){path='/companies';body=data;}
  if(state.modal==='companyProfile'){path='/companies/me';method='PATCH';body=data;}
  if(state.modal==='drive'){path=state.editingDriveId?`/drives/${state.editingDriveId}`:'/drives';method=state.editingDriveId?'PUT':'POST';body={...data,companyId:Number(data.companyId),packageLpa:Number(data.packageLpa),minCgpa:Number(data.minCgpa),eligibleBranches:data.eligibleBranches.split(',').map(x=>x.trim()).filter(Boolean),requiredSkills:data.requiredSkills.split(',').map(x=>x.trim()).filter(Boolean)};}
  if(state.modal==='recruiter'){path='/admin/users/recruiters';body={...data,companyId:Number(data.companyId)};}
  const submittedType=state.modal;const editing=Boolean(state.editingDriveId);await api(path,{method,body:JSON.stringify(body)});closeModal();toast(editing?'Placement drive updated.':submittedType==='student'?'Student profile and login created.':submittedType==='recruiter'?'Recruiter account created.':'Record saved successfully.');await loadAll();
 }catch(e){toast(e.message);}}
async function applyToDrive(id){try{await api('/applications',{method:'POST',body:JSON.stringify({driveId:Number(id)})});toast('Application submitted. Your status is read-only.');await loadAll();}catch(e){toast(e.message);}}
async function softDelete(kind,id){const labels={student:'student profile',company:'company',drive:'placement drive'};if(!confirm(`Soft delete this ${labels[kind]}? It will be hidden from active lists; historical application data will be retained.`))return;try{await api(`/${kind==='student'?'students':kind==='company'?'companies':'drives'}/${id}`,{method:'DELETE'});toast(`${labels[kind]} archived successfully.`);await loadAll();}catch(e){toast(e.message);}}
async function login(email,password){$('#loginError').textContent='';try{const result=await api('/auth/login',{method:'POST',body:JSON.stringify({email,password})});state.token=result.accessToken;state.user=result.user;localStorage.setItem('campusOsToken',state.token);$('#loginScreen').classList.add('hidden');$('#appShell').hidden=false;applyRoleVisibility();go('overview');await loadAll();}catch(e){$('#loginError').textContent=e.message;}}
async function restoreSession(){if(!state.token){showLogin();return;}try{state.user=await api('/auth/me');$('#loginScreen').classList.add('hidden');$('#appShell').hidden=false;applyRoleVisibility();go('overview');await loadAll();}catch(e){forceLogout('Please sign in to continue.');}}

// Event wiring
$('#loginForm').addEventListener('submit',e=>{e.preventDefault();login($('#loginEmail').value.trim(),$('#loginPassword').value);});
function logout(){forceLogout('You have signed out.');}
$('#logoutBtn').addEventListener('click',logout);$('#topLogout').addEventListener('click',logout);
$('#menuToggle').addEventListener('click',()=>$('#sidebar').classList.toggle('open'));
$('#refreshBtn').addEventListener('click',async()=>{await loadAll();toast('Workspace refreshed.');});
$('#modalClose').addEventListener('click',closeModal);$('#modalCancel').addEventListener('click',closeModal);$('#modalBackdrop').addEventListener('click',e=>{if(e.target===$('#modalBackdrop'))closeModal();});$('#modalForm').addEventListener('submit',submitModal);
$('#studentSearch').addEventListener('input',renderStudents);$('#applicationSearch').addEventListener('input',renderApplications);
$('#myProfileForm').addEventListener('submit',async e=>{e.preventDefault();const data=new FormData(e.currentTarget);const body={name:String(data.get('name')||'').trim(),skills:String(data.get('skills')||'').split(',').map(x=>x.trim()).filter(Boolean)};try{state.myStudent=await api('/students/me',{method:'PATCH',body:JSON.stringify(body)});renderMyProfile();toast('Profile updated.');}catch(err){toast(err.message);}});
$('#refreshMatchesBtn').addEventListener('click',loadStudentMatches);
$('#matchStudent')?.addEventListener('change',e=>showRecommendations(e.target.value));
$('#applicationsTable').addEventListener('change',async e=>{const select=e.target.closest('[data-status-id]');if(!select||!select.value)return;const next=select.value;select.disabled=true;try{await api(`/applications/${select.dataset.statusId}/status`,{method:'PATCH',body:JSON.stringify({status:next,note:'Updated from administrator dashboard.'})});toast(`Application moved to ${next}.`);await loadAll();}catch(err){toast(err.message);select.value='';select.disabled=false;}});
document.addEventListener('click',e=>{
 const nav=e.target.closest('[data-view]');if(nav)go(nav.dataset.view);
 const modal=e.target.closest('[data-modal]');if(modal)openModal(modal.dataset.modal);
 const apply=e.target.closest('[data-apply-drive]');if(apply)applyToDrive(apply.dataset.applyDrive);
 const delStudent=e.target.closest('[data-delete-student]');if(delStudent)softDelete('student',delStudent.dataset.deleteStudent);
 const delCompany=e.target.closest('[data-delete-company]');if(delCompany)softDelete('company',delCompany.dataset.deleteCompany);
 const companyApproval=e.target.closest('[data-company-approval]');if(companyApproval)setCompanyApproval(companyApproval.dataset.companyApproval,companyApproval.dataset.approvalStatus);
 const exportButton=e.target.closest('[data-export-applications]');if(exportButton&&isAdmin())exportApplications();
 const editDrive=e.target.closest('[data-edit-drive]');if(editDrive)openModal('drive',editDrive.dataset.editDrive);
 const delDrive=e.target.closest('[data-delete-drive]');if(delDrive)softDelete('drive',delDrive.dataset.deleteDrive);
 const rec=e.target.closest('[data-recommend]');if(rec&&isAdmin()){go('intelligence');setTimeout(()=>{$('#matchStudent').value=rec.dataset.recommend;showRecommendations(rec.dataset.recommend);},40);}
});
restoreSession();
