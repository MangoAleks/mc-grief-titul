#requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$Libraries,
    [Parameter(Mandatory)][string]$Jdk
)
$ErrorActionPreference='Stop'
$Libraries=(Resolve-Path $Libraries).Path
$Jdk=(Resolve-Path $Jdk).Path
$root=$PSScriptRoot
$work=Join-Path $root ('build/variants/'+[guid]::NewGuid().ToString('N'))
$release=Join-Path $root 'build/releases'
New-Item -ItemType Directory -Force -Path $release | Out-Null
$translations=[ordered]@{
    'Уже есть в коллекции • '='Already owned • '
    'Выигран титул • '='Title won • '
    'ЛКМ • Следующий режим'='Left click • Next mode'
    'ПКМ • Предыдущий режим'='Right click • Previous mode'
    'Сортировка'='Sort order'
    'По разделам'='By category'
    'Подряд'='Catalog order'
    'По алфавиту'='Alphabetical'
    'Вразброс'='Shuffle'
    'Поиск по титулам'='Title search'
    'Поиск по всем покупкам'='Search all purchased titles'
    'Сбросить поиск'='Clear search'
    'Все покупки'='All purchases'
    'Ничего не найдено'='No matches'
    'Попробуй другой запрос'='Try another search'
    'Название или часть названия'='Enter a full or partial title'
    'Найти'='Search'
    'Отмена'='Cancel'
    'Запрос: '='Query: '
    'Поиск'='Search'
    'Мои титулы'='My Titles'
    'Страница '='Page '
    'Предыдущая страница'='Previous page'
    'Следующая страница'='Next page'
    'Пока нет титулов'='No titles yet'
    'Купи титул в любом разделе'='Buy a title in any category'
    'Куплено: '='Owned: '
    '/titul или /tituls'='/titul or /tituls'
    'Титул стоит 500 риликов. Купленные титулы можно менять бесплатно.'='Each title costs 500 points. Switch between owned titles for free.'
    'Оформление FG доступно только вручную'='Manual FG resource pack installation required'
    'Открыть меню можно только в игре.'='Only players can open this menu.'
    'Оформление меню титулов FG'='FG title menu theme'
    'Выбран титул «'='Selected title «'
    'Титул снят'='Title removed'
    'Не хватает риликов. Цена титула — '='Not enough points. Price: '
    'PlayerPoints отклонил оплату. Титул не выдан.'='PlayerPoints declined the payment. You did not receive the title.'
    'Куплен титул «'='Purchased «'
    '» за '='» for '
    ' риликов'=' points'
    'Мемы'='Memes'
    'Визуалы'='Visuals'
    'Стихии'='Elements'
    'Новый год'='New Year'
    'ТИТУЛЫ'='TITLES'
    'Купить за '='Buy for '
    'Да, купить'='Yes, buy'
    'Списать '='Pay '
    'Нет, назад'='No, go back'
    'Вернуться без покупки'='Return without buying'
    'Назад'='Back'
    'К списку титулов'='Back to titles'
    'Нажми, чтобы открыть'='Click to open'
    'Снять титул'='Remove title'
    'Купленные титулы сохранятся.'='You keep all purchased titles.'
    '✓ Выбран'='✓ Selected'
    '✓ Куплен • Выбрать'='✓ Owned • Select'
    'Цена: '='Price: '
    'Не хватает: '='Still needed: '
    'Останется: '='Balance after purchase: '
    'Ваш баланс: '='Your balance: '
    'Покупка навсегда'='Permanent purchase'
    '"Нет"'='"None"'
    'ИНФОРМАЦИЯ'='INFORMATION'
    'Активный титул: '='Active title: '
}
function Convert-TitleText([string]$text,[Collections.IDictionary]$dictionary){
    foreach($key in $dictionary.Keys){
        if(!$text.Contains($key)){throw "Missing translation source: $key"}
        $text=$text.Replace($key,$dictionary[$key])
    }
    return $text
}
foreach($brand in 'FG','RW'){
    foreach($lang in 'RU','EN'){
        $name="TitleMenu-0.7.7-$brand-$lang"
        $dir=Join-Path $work $name
        New-Item -ItemType Directory -Path "$dir/tools" -Force | Out-Null
        Copy-Item -LiteralPath "$root/src" -Destination $dir -Recurse
        foreach($file in 'build.ps1','tools/DrawMenu.java','tools/PurchaseTest.java'){
            Copy-Item -LiteralPath "$root/$file" -Destination "$dir/$file"
        }
        $java="$dir/src/main/java/local/titlemenu/TitleMenu.java"
        $renderer="$dir/tools/DrawMenu.java"
        $descriptor="$dir/src/main/resources/plugin.yml"
        $code=Get-Content $java -Raw
        $art=Get-Content $renderer -Raw
        $yml=Get-Content $descriptor -Raw
        if($lang -eq 'EN'){
            $code=Convert-TitleText $code $translations
            $yml=Convert-TitleText $yml ([ordered]@{
                'Открывает меню титулов FG'='Open the FG title menu'
                'Доступ к меню титулов'='Access the title menu'
            })
            $art=Convert-TitleText $art ([ordered]@{
                'МОИ ТИТУЛЫ'='MY TITLES'
                'МЕМЫ'='MEMES'
                'ВИЗУАЛЫ'='VISUALS'
                'СТИХИИ'='ELEMENTS'
                'НОВЫЙ ГОД'='NEW YEAR'
                'КУПИТЬ ЗА 500?'='BUY FOR 500?'
                'FG • Титулы'='FG • Titles'
                'if(submenu)letters=heading.chars()'='letters=(submenu?heading:"TITLES").chars()'
                "case 'Г' ->"="case 'F' -> `"11111/10000/10000/11110/10000/10000/10000`"; case 'Г' ->"
            })
            foreach($line in ($code -split '\r?\n')){
                if($line -match '[А-Яа-яЁё]' -and $line -notmatch '^\s*case "'){
                    throw "Untranslated string: $line"
                }
            }
        }
        if($brand -eq 'RW'){
            # Preserve plugin, PDC, resource namespace and PlaceholderAPI identifiers.
            $code=$code.Replace('FG','RW').Replace('equalsIgnoreCase("fg")','equalsIgnoreCase("rw")')
            $art=Convert-TitleText $art ([ordered]@{
                'glyph("11111/10000/10000/11110/10000/10000/10000",77,-15,white,2);'="glyph(letter('R'),77,-15,white,2);"
                'glyph("01111/10000/10000/10111/10001/10001/01111",89,-15,gold,2);'="glyph(letter('W'),89,-15,gold,2);"
            })
            $art=$art.Replace('FG','RW')
            $yml=$yml.Replace('FG','RW')
            (Get-Content "$dir/build.ps1" -Raw).Replace('FG.zip','RW.zip') | Set-Content "$dir/build.ps1" -NoNewline -Encoding utf8
        }
        Set-Content $java -Value $code -NoNewline -Encoding utf8
        Set-Content $renderer -Value $art -NoNewline -Encoding utf8
        Set-Content $descriptor -Value $yml -NoNewline -Encoding utf8
        Push-Location $dir
        try{
            & ./build.ps1 -Libraries $Libraries -Jdk $Jdk
            if($LASTEXITCODE){throw "Build failed: $name"}
            Copy-Item 'TitleMenu-0.7.7.jar' "$release/$name.jar"
            Copy-Item "build/$brand.zip" "$release/$name-pack.zip"
            Copy-Item "build/$brand.png" "$release/$name.png"
            Copy-Item "build/page_255.png" "$release/$name-confirm.png"
        }finally{Pop-Location}
    }
}
