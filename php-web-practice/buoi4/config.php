<?php
declare(strict_types=1);
define('ROOT_DIR',__DIR__);define('SITE_DIR',ROOT_DIR.'/site');define('PAGES_DIR',SITE_DIR.'/pages');define('LAYOUTS_DIR',SITE_DIR.'/layouts');define('INCLUDES_DIR',SITE_DIR.'/includes');define('ASSETS_DIR',SITE_DIR.'/assets');define('UPLOAD_DIR',ROOT_DIR.'/upload');
$scriptDir=str_replace('\\','/',dirname($_SERVER['SCRIPT_NAME']??'/'));define('BASE_URL',rtrim($scriptDir,'/')===''?'':rtrim($scriptDir,'/'));
function url(string $route='/'):string{$route=trim($route,'/');return BASE_URL.'/'.($route===''?'':$route);}
function asset(string $path):string{return BASE_URL.'/site/assets/'.ltrim($path,'/');}
function uploadUrl(string $filename):string{return BASE_URL.'/upload/'.rawurlencode(basename($filename));}
function h(mixed $value):string{return htmlspecialchars((string)$value,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');}
