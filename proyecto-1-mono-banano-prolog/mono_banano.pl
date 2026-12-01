% ======================================
% Posiciones
% ======================================

lugar(puerta).  % define que la puerta es un lugar valido
lugar(ventana). % define que la ventana es un lugar valido
lugar(centro).  % define que el centro es un lugar valido

% ======================================
% Estado inical
% ======================================

% define donde empieza todo: mono en puerta, caja en ventana, mono abajo y sin banano
inicial(estado(puerta, ventana, no, no)).

% ======================================
% Estado final
% ======================================

% define que ganamos cuando el ultimo elemento (el banano) sea "si"
meta(estado(_, _, _, si)).

% ======================================
% Acciones
% ======================================

% el mono cambia de posicion si no esta subido a la caja
accion(estado(X, C, no, B), mover(Y), estado(Y, C, no, B)) :-
    lugar(Y), % verifica que el destino sea un lugar real
    X \= Y.   % evita que el mono se mueva al mismo sitio donde ya esta

% el mono mueve la caja a un nuevo lugar si estan en el mismo sitio
accion(estado(X, X, no, B), empujar(Y), estado(Y, Y, no, B)) :-
    lugar(Y), % verifica que el destino de la caja sea valido
    X \= Y.   % evita empujar la caja al mismo lugar donde ya esta

% el mono se sube a la caja si esta en el mismo lugar que ella
accion(estado(X, X, no, B), subir, estado(X, X, si, B)).

% el mono se baja de la caja (cambia el estado de "si" a "no")
accion(estado(X, X, si, B), bajar, estado(X, X, no, B)).

% el mono agarra el banano solo si esta en el centro, sobre la caja y no lo tenia antes
accion(estado(centro, centro, si, no), coger,
       estado(centro, centro, si, si)).

% ======================================
% Heuristica
% ======================================

% calcula que tan cerca estamos de ganar sumando distancias y faltas
heuristica(estado(M, C, S, T), H) :-
    distancia(M, C, D1),      % cuanto le falta al mono para llegar a la caja
    distancia(C, centro, D2), % cuanto le falta a la caja para llegar al centro
    penalizacion_subido(S, P1), % suma puntos si el mono aun no se ha subido
    penalizacion_banano(T, P2), % suma puntos si el mono aun no tiene el banano
    H is D1 + D2 + P1 + P2.   % total de la "distancia" matematica a la meta

% si dos objetos estan en el mismo sitio, la distancia es cero
distancia(X, X, 0).
% si estan en sitios diferentes, la distancia cuenta como uno
distancia(_, _, 1).

% si ya esta subido no hay castigo
penalizacion_subido(si, 0).
% si no esta subido sumamos 1 para decir que falta un paso
penalizacion_subido(no, 1).

% si ya tiene el banano no hay castigo
penalizacion_banano(si, 0).
% si no lo tiene sumamos 1 para indicar que falta el objetivo principal
penalizacion_banano(no, 1).

% ======================================
% Busqueda
% ======================================

% punto de entrada: arranca la busqueda desde el estado inicial
buscar :-
    inicial(E),                        % carga el punto de partida
    amplitud_bestfirst([[E]], Sol),    % busca la solucion usando la lista de estados
    reverse(Sol, Camino),              % voltea la lista para que salga de inicio a fin
    imprimir_camino(Camino).           % muestra el resultado en pantalla

% ======================================
% Busqueda Best-First
% ======================================

% si el primer estado de la lista es la meta, ya terminamos
amplitud_bestfirst([[Estado|Camino]|_], [Estado|Camino]) :-
    meta(Estado).

% si no hemos llegado a la meta, seguimos explorando
amplitud_bestfirst([[Estado|Camino]|RestoCola], Solucion) :-

    % busca todas las acciones posibles que el mono puede hacer ahora
    findall([Hijo,Estado|Camino],
        (accion(Estado, _, Hijo),
         \+ member(Hijo, [Estado|Camino])), % evita que el mono entre en un bucle infinito
        Hijos),

    % organiza los posibles movimientos del mejor al peor segun la heuristica
    evaluar_y_ordenar(Hijos, Ordenados),

    % se queda solo con las 2 mejores opciones para no explorar caminos inutiles
    tomar_dos(Ordenados, Mejores),

    % mete esos movimientos a la lista de espera para seguir revisando
    append(RestoCola, Mejores, NuevaCola),

    % repite el proceso con la nueva lista
    amplitud_bestfirst(NuevaCola, Solucion).

% ======================================
% Ordenar 
% ======================================

% toma la lista de movimientos y los ordena por su valor de conveniencia
evaluar_y_ordenar(Lista, Ordenada) :-
    map_list_to_pairs(valor_heuristico, Lista, Pares), % le pone su puntaje a cada camino
    keysort(Pares, Ordenados),                         % los ordena de menor a mayor puntaje
    pairs_values(Ordenados, Ordenada).                % limpia los puntajes y deja solo los estados

% extrae el estado actual de un camino para calcularle su heuristica
valor_heuristico([Estado|_], H) :-
    heuristica(Estado, H).

% ======================================
% Tomar dos hijos
% ======================================

% si hay muchos caminos posibles, elige los dos mas prometedores
tomar_dos([A,B|_], [A,B]).
% si solo hay un camino posible, lo toma
tomar_dos([A], [A]).
% si no hay salida, devuelve una lista vacia
tomar_dos([], []).

% ======================================
% FORMATO DE IMPRESION
% ======================================

% traduce los nombres largos a letras cortas para que se vea bonito al imprimir
convertir_lugar(puerta,'P').
convertir_lugar(ventana,'V').
convertir_lugar(centro,'C').

convertir_subido(si,'SI').
convertir_subido(no,'NO').

convertir_banano(si,'TB').
convertir_banano(no,'NB').

% escribe en la pantalla el estado actual con el formato (M,C,S,B)
imprimir_estado(estado(M,C,S,B)) :-
    convertir_lugar(M,PM),
    convertir_lugar(C,PC),
    convertir_subido(S,PS),
    convertir_banano(B,PB),
    write('('),write(PM),write(','),write(PC),write(','),write(PS),write(','),write(PB),write(')').

% ======================================
% Imprimir camino
% ======================================

% imprime el primer estado y luego sigue con los demas
imprimir_camino([Inicial|Resto]) :-
    write('Estado inicial: '),
    imprimir_estado(Inicial), nl,nl,
    imprimir_intermedios(Resto).

% imprime el ultimo estado cuando ya llegamos a la meta
imprimir_intermedios([Final]) :-
    write('Estado meta: '),
    imprimir_estado(Final), nl.

% imprime un estado intermedio y llama a la funcion para el siguiente
imprimir_intermedios([Estado|Resto]) :-
    write('Siguiente estado -> '),
    imprimir_estado(Estado), nl,
    imprimir_intermedios(Resto).